package com.example.counter.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.HorizontalDivider
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.filled.Share
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.History
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.counter.R
import com.example.counter.model.PresetDhikrRepository
import com.example.counter.tasks.DhikrTask
import com.example.counter.tasks.TaskPeriod
import com.example.counter.tasks.TaskRepository
import com.example.counter.tasks.taskTitle
import com.example.counter.ui.theme.CardBackground
import com.example.counter.ui.theme.DangerRed
import com.example.counter.ui.theme.DarkBackground
import com.example.counter.ui.theme.GoldYellow
import com.example.counter.ui.theme.PrimaryNeon
import com.example.counter.ui.theme.TextPrimary
import com.example.counter.ui.theme.TextSecondary
import com.example.counter.ui.theme.LineColor
import com.example.counter.ui.theme.OnAccent
import java.text.NumberFormat
import java.time.LocalDate

/** Görevin rengi: hazır zikirse onun rengi, değilse ana mor. */
private fun taskAccent(task: DhikrTask): Color =
    PrimaryNeon

private fun formatTime(minutes: Int): String = "%02d:%02d".format(minutes / 60, minutes % 60)

private fun streakText(context: Context, task: DhikrTask, streak: Int): String {
    val res = when (task.period) {
        TaskPeriod.DAILY -> R.plurals.streak_days
        TaskPeriod.WEEKLY -> R.plurals.streak_weeks
        TaskPeriod.MONTHLY -> R.plurals.streak_months
    }
    return context.resources.getQuantityString(res, streak, streak)
}

/** "Görevler" sekmesi: aktif görevler, biten görevler ve yeni görev butonu. */
@Composable
fun TasksScreen(
    modifier: Modifier = Modifier,
    onOpenMenu: () -> Unit = {},
    onStartTask: (DhikrTask) -> Unit
) {
    val context = LocalContext.current
    val tasks by TaskRepository.tasks(context)
    val today = LocalDate.now()
    val activeTasks = tasks.filter { it.isActive(today) }
    val finishedTasks = tasks.filterNot { it.isActive(today) }

    var showEditor by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<DhikrTask?>(null) }
    var deleteCandidate by remember { mutableStateOf<DhikrTask?>(null) }
    // Takvim: "" = tüm görevler, görev kimliği = sadece o görev, null = kapalı
    var calendarFor by remember { mutableStateOf<String?>(null) }
    var showFinished by remember { mutableStateOf(false) }

    // Hatırlatma kurulunca bildirim izni: kapalıysa önce sistemden iste,
    // sistem artık sormuyorsa (iki kez reddedilmiş) ayarlara götüren kısa bir pencere göster
    var showNotifSettings by remember { mutableStateOf(false) }
    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        com.example.counter.settings.AppSettings.setNotificationAsked(context)
        if (!granted) {
            val activity = context as? android.app.Activity
            val canAskAgain = activity?.shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) ?: false
            if (!canAskAgain) showNotifSettings = true
        }
    }
    fun askNotificationPermissionIfNeeded() {
        val enabled = androidx.core.app.NotificationManagerCompat.from(context).areNotificationsEnabled()
        if (enabled) return
        val permissionMissing = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        val activity = context as? android.app.Activity
        val canAsk = permissionMissing && (
            !com.example.counter.settings.AppSettings.notificationAsked(context) ||
                activity?.shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) == true
            )
        if (canAsk) notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        else showNotifSettings = true
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 4.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                MenuButton(onOpenMenu)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.tasks_title),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.tasks_subtitle),
                        lineHeight = 18.sp,
                        style = androidx.compose.ui.text.TextStyle(lineBreak = androidx.compose.ui.text.style.LineBreak.Paragraph),
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                }
                // Aylık takvim: hangi gün ne yapıldı, eksikler
                Surface(
                    onClick = { calendarFor = "" },
                    shape = RoundedCornerShape(12.dp),
                    color = CardBackground,
                    border = BorderStroke(1.dp, LineColor)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = PrimaryNeon, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.calendar_title), fontSize = 14.sp, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                    }
                }
                }
            }

            if (activeTasks.isEmpty()) {
                item {
                    EmptyTasksCard(onCreate = { editingTask = null; showEditor = true })
                }
            }

            items(activeTasks, key = { it.id }) { task ->
                TaskCard(
                    task = task,
                    today = today,
                    onStart = { onStartTask(task) },
                    onEdit = { editingTask = task; showEditor = true },
                    onEnd = { TaskRepository.endTask(context, task.id) },
                    onDelete = { deleteCandidate = task },
                    onCalendar = { calendarFor = task.id }
                )
            }

            // Biten görevler listeyi kalabalıklaştırmasın: tek satır, dokununca ayrı ekranda
            if (finishedTasks.isNotEmpty()) {
                item {
                    Surface(
                        onClick = { showFinished = true },
                        shape = RoundedCornerShape(14.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, LineColor),
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                            Icon(Icons.Default.History, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(stringResource(R.string.task_finished_view), fontSize = 15.sp, color = TextPrimary, modifier = Modifier.weight(1f))
                            Text("${finishedTasks.size}", fontSize = 14.sp, color = TextSecondary)
                            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = { editingTask = null; showEditor = true },
            icon = { Icon(Icons.Default.Add, contentDescription = null) },
            text = { Text(stringResource(R.string.task_new), fontWeight = FontWeight.Bold) },
            containerColor = PrimaryNeon,
            contentColor = OnAccent,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 20.dp)
        )
    }

    if (showEditor) {
        TaskEditorSheet(
            initial = editingTask,
            onDismiss = { showEditor = false },
            onSave = { presetId, customName, target, period, duration, reminder ->
                val existing = editingTask
                if (existing == null) {
                    TaskRepository.create(context, presetId, customName, target, period, duration, reminder)
                } else {
                    TaskRepository.update(
                        context,
                        existing.copy(
                            presetId = presetId,
                            customName = customName,
                            target = target,
                            durationPeriods = duration,
                            reminderMinutes = reminder
                        )
                    )
                }
                if (reminder != null) askNotificationPermissionIfNeeded()
                showEditor = false
            },
            onSaveHatim = { presetId, customName, total, days, reminder ->
                val existing = editingTask
                if (existing == null) {
                    TaskRepository.create(
                        context, presetId, customName, total, TaskPeriod.DAILY, days, reminder, hatim = true
                    )
                } else {
                    TaskRepository.update(
                        context,
                        existing.copy(
                            presetId = presetId, customName = customName, target = total,
                            durationPeriods = days, reminderMinutes = reminder
                        )
                    )
                }
                if (reminder != null) askNotificationPermissionIfNeeded()
                showEditor = false
            }
        )
    }

    if (showNotifSettings) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showNotifSettings = false },
            title = { Text(stringResource(R.string.notif_perm_title), color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = { Text(stringResource(R.string.notif_perm_text), color = TextSecondary) },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    showNotifSettings = false
                    val intent = android.content.Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                        .putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, context.packageName)
                        .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                    runCatching { context.startActivity(intent) }
                }) { Text(stringResource(R.string.notif_perm_open), color = PrimaryNeon, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showNotifSettings = false }) {
                    Text(stringResource(R.string.cancel), color = TextSecondary)
                }
            },
            containerColor = CardBackground
        )
    }

    if (showFinished) {
        FinishedTasksScreen(
            tasks = finishedTasks,
            today = today,
            onClose = { showFinished = false },
            onCalendar = { calendarFor = it.id },
            onDelete = { deleteCandidate = it }
        )
    }

    calendarFor?.let { id ->
        CalendarScreen(onlyTaskId = id.ifEmpty { null }, onClose = { calendarFor = null }, onStartTask = { calendarFor = null; onStartTask(it) })
    }

    deleteCandidate?.let { task ->
        AlertDialog(
            onDismissRequest = { deleteCandidate = null },
            title = { Text(stringResource(R.string.task_delete_title), fontWeight = FontWeight.Bold, color = TextPrimary) },
            text = { Text(stringResource(R.string.task_delete_msg), color = TextSecondary) },
            confirmButton = {
                TextButton(
                    onClick = {
                        TaskRepository.delete(context, task.id)
                        deleteCandidate = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = DangerRed)
                ) { Text(stringResource(R.string.task_menu_delete), fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(
                    onClick = { deleteCandidate = null },
                    colors = ButtonDefaults.textButtonColors(contentColor = TextSecondary)
                ) { Text(stringResource(R.string.cancel)) }
            },
            containerColor = CardBackground,
            shape = RoundedCornerShape(24.dp)
        )
    }
}

@Composable
private fun EmptyTasksCard(onCreate: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(AppStyle.CardRadius),
        color = CardBackground,
        border = BorderStroke(1.dp, PrimaryNeon.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(PrimaryNeon.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.TaskAlt, contentDescription = null, tint = GoldYellow, modifier = Modifier.size(28.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.tasks_empty_title),
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.tasks_empty_text),
                fontSize = 14.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))
            AppPrimaryButton(text = stringResource(R.string.task_new), onClick = onCreate)
        }
    }
}

@Composable
private fun TaskCard(
    task: DhikrTask,
    today: LocalDate,
    onStart: () -> Unit,
    onEdit: () -> Unit,
    onEnd: () -> Unit,
    onDelete: () -> Unit,
    onCalendar: () -> Unit = {}
) {
    val context = LocalContext.current
    val accent = taskAccent(task)
    val nf = remember { NumberFormat.getInstance() }
    val current = task.currentCount(today)
    val done = task.isCurrentCompleted(today)
    val streak = task.streak(today)
    var menuOpen by remember { mutableStateOf(false) }

    val targetLabel = if (task.hatim && task.groupId == null) stringResource(R.string.hatim_title) + " · " + nf.format(task.target)
    else if (task.hatim) stringResource(R.string.hatim_share_label, nf.format(task.target - task.hatimBase))
    else stringResource(
        when (task.period) {
            TaskPeriod.DAILY -> R.string.task_target_daily
            TaskPeriod.WEEKLY -> R.string.task_target_weekly
            TaskPeriod.MONTHLY -> R.string.task_target_monthly
        },
        nf.format(task.target)
    )
    val durationLabel = if (task.hatim) {
        task.hatimDailyNeed(today)?.takeIf { !done }?.let { stringResource(R.string.hatim_daily_need, nf.format(it)) }
            ?: task.durationPeriods?.let { context.resources.getQuantityString(R.plurals.n_days, it, it) }
            ?: stringResource(R.string.duration_unlimited)
    } else task.durationPeriods?.let { total ->
        stringResource(
            when (task.period) {
                TaskPeriod.DAILY -> R.string.task_day_of
                TaskPeriod.WEEKLY -> R.string.task_week_of
                TaskPeriod.MONTHLY -> R.string.task_month_of
            },
            task.periodIndex(today) + 1,
            total
        )
    } ?: stringResource(R.string.duration_unlimited)
    val progressLabel = if (task.hatim) stringResource(
        R.string.hatim_progress, nf.format(current - task.hatimBase), nf.format(task.target - task.hatimBase)
    ) else stringResource(
        when (task.period) {
            TaskPeriod.DAILY -> R.string.task_progress_today
            TaskPeriod.WEEKLY -> R.string.task_progress_week
            TaskPeriod.MONTHLY -> R.string.task_progress_month
        },
        nf.format(current),
        nf.format(task.target)
    )

    Surface(
        shape = RoundedCornerShape(AppStyle.CardRadius),
        color = if (done) accent.copy(alpha = 0.10f) else CardBackground,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f).padding(top = 8.dp)) {
                    Text(
                        text = taskTitle(context, task),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = (if (task.groupId != null)
                            (com.example.counter.group.GroupRepository.groups[task.groupId]?.name
                                ?: stringResource(R.string.group_badge)) + " · " else "") +
                            "$targetLabel · $durationLabel",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                }
                if (!task.hatim) IconButton(onClick = onCalendar) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = stringResource(R.string.calendar_title), tint = TextSecondary)
                }
                if (task.groupId == null) Box {
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = null, tint = TextSecondary)
                    }
                    DropdownMenu(
                        expanded = menuOpen,
                        onDismissRequest = { menuOpen = false },
                        containerColor = CardBackground
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.task_menu_edit), color = TextPrimary) },
                            leadingIcon = { Icon(Icons.Default.Edit, null, tint = TextSecondary) },
                            onClick = { menuOpen = false; onEdit() }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.cd_share), color = TextPrimary) },
                            leadingIcon = { Icon(Icons.Default.Share, null, tint = TextSecondary) },
                            onClick = {
                                menuOpen = false
                                com.example.counter.ShareInvite.share(
                                    context,
                                    context.getString(
                                        R.string.share_task,
                                        com.example.counter.tasks.taskTitle(context, task),
                                        java.text.NumberFormat.getInstance().format(task.target)
                                    ),
                                    com.example.counter.Invite(
                                        task.presetId,
                                        if (task.presetId == null) task.customName else null,
                                        task.target,
                                        if (task.durationPeriods == 1) null else task.period
                                    )
                                )
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.task_menu_finish), color = TextPrimary) },
                            leadingIcon = { Icon(Icons.Default.Flag, null, tint = TextSecondary) },
                            onClick = { menuOpen = false; onEnd() }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.task_menu_delete), color = DangerRed) },
                            leadingIcon = { Icon(Icons.Default.Delete, null, tint = DangerRed) },
                            onClick = { menuOpen = false; onDelete() }
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(end = 12.dp)) {
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = progressLabel,
                        fontSize = 13.sp,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    if (done) {
                        Text(
                            text = stringResource(R.string.task_done_badge),
                            fontSize = 13.sp,
                            color = GoldYellow,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { (current.toFloat() / task.target).coerceIn(0f, 1f) },
                    color = if (done) GoldYellow else accent,
                    trackColor = LineColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )

                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        if (streak > 0) {
                            Text(
                                text = streakText(context, task, streak),
                                fontSize = 12.sp,
                                color = GoldYellow,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        task.reminderMinutes?.let { minutes ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Alarm, null, tint = TextSecondary, modifier = Modifier.size(13.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(text = formatTime(minutes), fontSize = 12.sp, color = TextSecondary)
                            }
                        }
                    }
                    Button(
                        onClick = onStart,
                        shape = RoundedCornerShape(AppStyle.ButtonRadius),
                        colors = ButtonDefaults.buttonColors(containerColor = accent.copy(alpha = 0.9f)),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, null, tint = DarkBackground, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.task_start),
                            color = DarkBackground,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}

/** Biten görevler: ayrı tam ekran liste; her birinin takvimi açılabilir. */
@Composable
private fun FinishedTasksScreen(
    tasks: List<DhikrTask>,
    today: LocalDate,
    onClose: () -> Unit,
    onCalendar: (DhikrTask) -> Unit,
    onDelete: (DhikrTask) -> Unit
) {
    androidx.compose.ui.window.Dialog(
        onDismissRequest = onClose,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(color = DarkBackground, modifier = Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize().safeDrawingPadding()) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)) {
                    IconButton(onClick = onClose) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_close), tint = TextPrimary)
                    }
                    Text(stringResource(R.string.task_finished_section), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                }
                LazyColumn(
                    contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 4.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(tasks, key = { it.id }) { task ->
                        Box(Modifier.clickable(enabled = !task.hatim) { onCalendar(task) }) {
                            FinishedTaskCard(task = task, today = today, onDelete = { onDelete(task) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FinishedTaskCard(task: DhikrTask, today: LocalDate, onDelete: () -> Unit) {
    val context = LocalContext.current
    Surface(
        shape = RoundedCornerShape(AppStyle.CardRadius),
        color = CardBackground.copy(alpha = 0.6f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = taskTitle(context, task),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(
                        R.string.task_finished_summary,
                        task.completedPeriodCount(),
                        task.elapsedPeriods(today)
                    ),
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.task_menu_delete), tint = TextSecondary)
            }
        }
    }
}

/** Sayaç ekranının üstünde, bir görev için zikir çekilirken görünen şerit. */
@Composable
fun ActiveTaskBanner(
    task: DhikrTask,
    onExit: () -> Unit,
    /** Bugünkü diğer görevler: şeride dokununca liste açılır, istenen göreve geçilir. */
    tasks: List<DhikrTask> = emptyList(),
    onSwitch: (DhikrTask) -> Unit = {}
) {
    var switcherOpen by remember { mutableStateOf(false) }
    val canSwitch = tasks.any { it.id != task.id }
    val context = LocalContext.current
    val accent = taskAccent(task)
    val nf = remember { NumberFormat.getInstance() }
    val streak = task.streak()
    val progress = if (task.hatim) stringResource(
        R.string.hatim_progress,
        nf.format(task.currentCount() - task.hatimBase), nf.format(task.target - task.hatimBase)
    ) else stringResource(
        when (task.period) {
            TaskPeriod.DAILY -> R.string.task_progress_today
            TaskPeriod.WEEKLY -> R.string.task_progress_week
            TaskPeriod.MONTHLY -> R.string.task_progress_month
        },
        nf.format(task.currentCount()),
        nf.format(task.target)
    )
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box {
        Row(
            modifier = Modifier
                .clickable(enabled = canSwitch) { switcherOpen = true }
                .padding(start = 12.dp, top = 2.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.TaskAlt, null, tint = accent, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.task_active_banner, taskTitle(context, task)),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (streak > 0) "$progress · ${streakText(context, task, streak)}" else progress,
                    fontSize = 12.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (canSwitch) {
                Text(
                    text = stringResource(R.string.task_switch),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = accent
                )
                Icon(Icons.Default.ArrowDropDown, null, tint = accent)
            }
            IconButton(onClick = onExit) {
                Icon(Icons.Default.Close, contentDescription = stringResource(R.string.task_exit_cd), tint = TextSecondary)
            }
        }
        DropdownMenu(
            expanded = switcherOpen,
            onDismissRequest = { switcherOpen = false },
            containerColor = CardBackground
        ) {
            val nf2 = NumberFormat.getInstance()
            // Bitmemişler üstte, bitenler altta ✓ ile
            tasks.sortedBy { it.isCurrentCompleted() }.forEach { t ->
                val done = t.isCurrentCompleted()
                val shown = t.currentCount() - t.hatimBase
                val goal = t.target - t.hatimBase
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(
                                taskTitle(context, t),
                                color = TextPrimary,
                                fontWeight = if (t.id == task.id) FontWeight.Bold else FontWeight.Normal
                            )
                            Text(
                                nf2.format(shown) + " / " + nf2.format(goal),
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                    },
                    trailingIcon = {
                        if (done) Icon(Icons.Default.CheckCircle, null, tint = PrimaryNeon, modifier = Modifier.size(18.dp))
                    },
                    onClick = {
                        switcherOpen = false
                        if (t.id != task.id) onSwitch(t)
                    }
                )
            }
            HorizontalDivider(color = LineColor)
            DropdownMenuItem(
                text = { Text(stringResource(R.string.task_free_dhikr), color = PrimaryNeon, fontWeight = FontWeight.SemiBold) },
                onClick = { switcherOpen = false; onExit() }
            )
        }
        }
    }
}

private const val DURATION_UNLIMITED = "unlimited"
private const val DURATION_CUSTOM = "custom"

private val HATIM_PERSONAL_DAYS = listOf(7, 10, 30, 40)

private fun durationOptions(period: TaskPeriod): List<Int> = when (period) {
    TaskPeriod.DAILY -> listOf(7, 30, 40)
    TaskPeriod.WEEKLY -> listOf(4, 12)
    TaskPeriod.MONTHLY -> listOf(3, 6, 12)
}

private fun targetOptions(period: TaskPeriod): List<Int> = when (period) {
    TaskPeriod.DAILY -> listOf(33, 99, 100, 500, 1000)
    TaskPeriod.WEEKLY -> listOf(500, 1000, 3000, 7000)
    TaskPeriod.MONTHLY -> listOf(1000, 3000, 10000, 40000)
}

/** Yeni görev oluşturma / düzenleme paneli. Düzenlemede periyot değiştirilemez (geçmiş bozulmasın). */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun TaskEditorSheet(
    initial: DhikrTask?,
    onDismiss: () -> Unit,
    onSave: (presetId: String?, customName: String?, target: Int, period: TaskPeriod, duration: Int?, reminder: Int?) -> Unit,
    title: String? = null,
    saveLabel: String? = null,
    extraValid: Boolean = true,
    headerContent: (@Composable () -> Unit)? = null,
    /** Doluysa hedeflerde "Hatim" seçeneği çıkar: tek seferlik, sıfırlanmayan toplam (süre = gün). */
    onSaveHatim: ((presetId: String?, customName: String?, total: Int, days: Int?, reminder: Int?) -> Unit)? = null
) {
    val context = LocalContext.current
    val nf = remember { NumberFormat.getInstance() }
    val presets = PresetDhikrRepository.presets
    val isEditing = initial != null

    var useCustom by rememberSaveable { mutableStateOf(initial != null && initial.presetId == null) }
    var presetId by rememberSaveable { mutableStateOf(initial?.presetId ?: presets.first().id) }
    var customName by rememberSaveable { mutableStateOf(initial?.customName.orEmpty()) }
    var period by rememberSaveable { mutableStateOf(initial?.period ?: TaskPeriod.DAILY) }
    var targetText by rememberSaveable {
        mutableStateOf((initial?.target ?: presets.first().targetCount).toString())
    }
    var durationSel by rememberSaveable {
        val d = initial?.durationPeriods
        val options = initial?.let { durationOptions(it.period) }.orEmpty()
        mutableStateOf(
            when {
                d == null -> DURATION_UNLIMITED
                d in options -> d.toString()
                else -> DURATION_CUSTOM
            }
        )
    }
    var customDurationText by rememberSaveable { mutableStateOf(initial?.durationPeriods?.toString().orEmpty()) }
    var reminderOn by rememberSaveable { mutableStateOf(initial == null || initial.reminderMinutes != null) }
    var reminderMinutes by rememberSaveable { mutableIntStateOf(initial?.reminderMinutes ?: (21 * 60)) }
    var showTimePicker by remember { mutableStateOf(false) }
    var pickerOpen by remember { mutableStateOf(false) }
    var showMore by rememberSaveable { mutableStateOf(initial != null) }
    // Hatim modu: hedef bir kere biriktirilen toplamdır (her gün sıfırlanmaz)
    var hatimMode by rememberSaveable { mutableStateOf(initial?.hatim == true) }
    val hatimAllowed = onSaveHatim != null && (!isEditing || initial?.hatim == true)

    val target = targetText.toIntOrNull()?.takeIf { it > 0 }
    val duration: Int? = when (durationSel) {
        DURATION_UNLIMITED -> null
        DURATION_CUSTOM -> customDurationText.toIntOrNull()?.takeIf { it > 0 }
        else -> durationSel.toIntOrNull()
    }
    val isValid = extraValid && target != null &&
        (!useCustom || customName.isNotBlank()) &&
        (durationSel != DURATION_CUSTOM || duration != null)

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedBorderColor = PrimaryNeon,
        unfocusedBorderColor = LineColor,
        cursorColor = PrimaryNeon,
        focusedPlaceholderColor = TextSecondary,
        unfocusedPlaceholderColor = TextSecondary
    )
    val chipColors = FilterChipDefaults.filterChipColors(
        containerColor = Color.Transparent,
        labelColor = TextSecondary,
        selectedContainerColor = PrimaryNeon,
        selectedLabelColor = OnAccent
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = DarkBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, bottom = 32.dp)
        ) {
            Text(
                text = title ?: stringResource(if (isEditing) R.string.task_edit else R.string.task_new),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            headerContent?.invoke()

            // 1. Zikir: tek satır seçici (dokununca liste açılır, en altta "Kendim yazayım")
            EditorLabel(stringResource(R.string.task_section_dhikr))
            Box {
                Surface(
                    onClick = { pickerOpen = true },
                    shape = RoundedCornerShape(12.dp),
                    color = CardBackground,
                    border = BorderStroke(1.dp, LineColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (useCustom) stringResource(R.string.task_dhikr_custom_selected)
                            else stringResource(presets.first { it.id == presetId }.titleRes),
                            fontSize = 16.sp,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(Icons.Default.ArrowDropDown, null, tint = TextSecondary)
                    }
                }
                DropdownMenu(
                    expanded = pickerOpen,
                    onDismissRequest = { pickerOpen = false },
                    containerColor = CardBackground
                ) {
                    presets.forEach { preset ->
                        DropdownMenuItem(
                            text = { Text(stringResource(preset.titleRes), color = TextPrimary) },
                            onClick = {
                                pickerOpen = false
                                useCustom = false
                                presetId = preset.id
                                if (!isEditing && hatimMode) targetText = (preset.hatimCount ?: preset.targetCount).toString()
                                else if (!isEditing && period == TaskPeriod.DAILY) targetText = preset.targetCount.toString()
                            }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.task_dhikr_custom), color = PrimaryNeon, fontWeight = FontWeight.SemiBold) },
                        leadingIcon = { Icon(Icons.Default.Add, null, tint = PrimaryNeon) },
                        onClick = { pickerOpen = false; useCustom = true }
                    )
                }
            }
            if (useCustom) {
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = customName,
                    onValueChange = { customName = it.take(60) },
                    placeholder = { Text(stringResource(R.string.task_custom_hint)) },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // 2. Periyot (düzenlerken sabit; hatimde periyot yok)
            if (!hatimMode) {
            EditorLabel(stringResource(R.string.task_section_period))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TaskPeriod.entries.forEach { p ->
                    FilterChip(
                        selected = p == period,
                        enabled = !isEditing || p == period,
                        onClick = {
                            if (p != period) {
                                period = p
                                targetText = targetOptions(p)[1].toString()
                                if (durationSel != DURATION_UNLIMITED && durationSel != DURATION_CUSTOM) {
                                    durationSel = DURATION_UNLIMITED
                                }
                            }
                        },
                        label = {
                            Text(
                                stringResource(
                                    when (p) {
                                        TaskPeriod.DAILY -> R.string.period_daily
                                        TaskPeriod.WEEKLY -> R.string.period_weekly
                                        TaskPeriod.MONTHLY -> R.string.period_monthly
                                    }
                                )
                            )
                        },
                        colors = chipColors
                    )
                }
            }
            if (period != TaskPeriod.DAILY) {
                Text(
                    text = stringResource(
                        if (period == TaskPeriod.WEEKLY) R.string.task_period_hint_weekly
                        else R.string.task_period_hint_monthly
                    ),
                    fontSize = 12.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            }

            // 3. Hedef adet
            EditorLabel(
                if (hatimMode) stringResource(R.string.hatim_total_label) else stringResource(
                    when (period) {
                        TaskPeriod.DAILY -> R.string.task_section_target_daily
                        TaskPeriod.WEEKLY -> R.string.task_section_target_weekly
                        TaskPeriod.MONTHLY -> R.string.task_section_target_monthly
                    }
                )
            )
            val selectedPreset = presets.firstOrNull { it.id == presetId }?.takeIf { !useCustom }
            val knownHatim = selectedPreset?.takeIf { !it.hatimSuggested }?.hatimCount
            // Hatim sayısı bilinmeyen bir zikre geçilirse hatim seçimi kalkar
            androidx.compose.runtime.LaunchedEffect(knownHatim) {
                if (!isEditing && hatimMode && knownHatim == null) {
                    hatimMode = false
                    targetText = targetOptions(period)[1].toString()
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Hatim seçeneği: sadece bilinen bir hatim sayısı olan zikirlerde (ayrı ve belirgin)
                if (hatimAllowed && (knownHatim != null || (isEditing && hatimMode))) {
                    val known = knownHatim
                    FilterChip(
                        selected = hatimMode,
                        onClick = {
                            if (!isEditing) {
                                hatimMode = true
                                known?.let { targetText = it.toString() }
                                if (durationSel != DURATION_UNLIMITED && durationSel != DURATION_CUSTOM) durationSel = DURATION_UNLIMITED
                            }
                        },
                        leadingIcon = { Icon(Icons.Default.AutoStories, null, modifier = Modifier.size(16.dp)) },
                        label = {
                            Text(
                                if (known != null) stringResource(R.string.hatim_title) + " · " + nf.format(known)
                                else stringResource(R.string.hatim_title),
                                fontWeight = FontWeight.SemiBold
                            )
                        },
                        colors = chipColors
                    )
                }
                targetOptions(period).forEach { value ->
                    FilterChip(
                        selected = !hatimMode && targetText == value.toString(),
                        onClick = {
                            targetText = value.toString()
                            if (!isEditing) hatimMode = false
                        },
                        label = { Text(nf.format(value)) },
                        colors = chipColors
                    )
                }
            }
            if (hatimMode) {
                Text(
                    text = stringResource(R.string.hatim_personal_note),
                    fontSize = 12.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
            OutlinedTextField(
                value = targetText,
                onValueChange = { new -> targetText = new.filter { it.isDigit() }.take(7) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            // Süre ve hatırlatma: varsayılanlar yeterli (süresiz, 21:00); istersen aç
            Spacer(Modifier.height(12.dp))
            TextButton(onClick = { showMore = !showMore }) {
                Text(
                    text = stringResource(R.string.task_more_settings),
                    color = PrimaryNeon,
                    fontWeight = FontWeight.SemiBold
                )
                Icon(
                    if (showMore) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    null, tint = PrimaryNeon
                )
            }
            if (showMore) {
            // 4. Süre
            EditorLabel(stringResource(R.string.task_section_duration))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = durationSel == DURATION_UNLIMITED,
                    onClick = { durationSel = DURATION_UNLIMITED },
                    label = { Text(stringResource(R.string.duration_unlimited)) },
                    colors = chipColors
                )
                (if (hatimMode) HATIM_PERSONAL_DAYS else durationOptions(period)).forEach { n ->
                    FilterChip(
                        selected = durationSel == n.toString(),
                        onClick = { durationSel = n.toString() },
                        label = { Text(durationText(context, if (hatimMode) TaskPeriod.DAILY else period, n)) },
                        colors = chipColors
                    )
                }
                FilterChip(
                    selected = durationSel == DURATION_CUSTOM,
                    onClick = { durationSel = DURATION_CUSTOM },
                    label = { Text(stringResource(R.string.duration_custom)) },
                    colors = chipColors
                )
            }
            if (durationSel == DURATION_CUSTOM) {
                OutlinedTextField(
                    value = customDurationText,
                    onValueChange = { new -> customDurationText = new.filter { it.isDigit() }.take(4) },
                    placeholder = { Text(stringResource(R.string.duration_custom_hint)) },
                    suffix = {
                        val n = customDurationText.toIntOrNull() ?: 0
                        Text(durationUnit(context, if (hatimMode) TaskPeriod.DAILY else period, n), color = TextSecondary)
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // 5. Hatırlatma
            EditorLabel(stringResource(R.string.task_section_reminder))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.task_reminder_desc),
                    fontSize = 13.sp,
                    color = TextSecondary,
                    modifier = Modifier.weight(1f).padding(end = 12.dp)
                )
                Switch(
                    checked = reminderOn,
                    onCheckedChange = { reminderOn = it },
                    colors = SwitchDefaults.colors(checkedTrackColor = PrimaryNeon)
                )
            }
            if (reminderOn) {
                TextButton(onClick = { showTimePicker = true }) {
                    Icon(Icons.Default.Alarm, null, tint = GoldYellow, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.task_reminder_time, formatTime(reminderMinutes)),
                        color = GoldYellow,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            }

            Spacer(Modifier.height(20.dp))
            Button(
                onClick = {
                    target?.let { t ->
                        if (hatimMode && onSaveHatim != null) {
                            onSaveHatim(
                                if (useCustom) null else presetId,
                                if (useCustom) customName.trim() else null,
                                t, duration, if (reminderOn) reminderMinutes else null
                            )
                            return@let
                        }
                        onSave(
                            if (useCustom) null else presetId,
                            if (useCustom) customName.trim() else null,
                            t,
                            period,
                            duration,
                            if (reminderOn) reminderMinutes else null
                        )
                    }
                },
                enabled = isValid,
                shape = RoundedCornerShape(AppStyle.ButtonRadius),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon),
                modifier = Modifier.fillMaxWidth().height(AppStyle.ButtonHeight)
            ) {
                Text(
                    text = saveLabel ?: stringResource(if (isEditing) R.string.save else R.string.task_create),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = OnAccent
                )
            }
        }
    }

    if (showTimePicker) {
        val timeState = rememberTimePickerState(
            initialHour = reminderMinutes / 60,
            initialMinute = reminderMinutes % 60,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text(stringResource(R.string.task_pick_time), color = TextPrimary) },
            text = { TimePicker(state = timeState) },
            confirmButton = {
                TextButton(onClick = {
                    reminderMinutes = timeState.hour * 60 + timeState.minute
                    showTimePicker = false
                }) { Text(stringResource(R.string.task_ok), color = GoldYellow, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text(stringResource(R.string.cancel), color = TextSecondary)
                }
            },
            containerColor = CardBackground
        )
    }
}

@Composable
internal fun EditorLabel(text: String) {
    Text(
        text = text,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = TextPrimary,
        modifier = Modifier.padding(top = 20.dp, bottom = 8.dp)
    )
}

private fun durationText(context: Context, period: TaskPeriod, n: Int): String {
    val res = when (period) {
        TaskPeriod.DAILY -> R.plurals.n_days
        TaskPeriod.WEEKLY -> R.plurals.n_weeks
        TaskPeriod.MONTHLY -> R.plurals.n_months
    }
    return context.resources.getQuantityString(res, n, n)
}

private fun durationUnit(context: Context, period: TaskPeriod, n: Int): String {
    val res = when (period) {
        TaskPeriod.DAILY -> R.plurals.unit_days
        TaskPeriod.WEEKLY -> R.plurals.unit_weeks
        TaskPeriod.MONTHLY -> R.plurals.unit_months
    }
    return context.resources.getQuantityString(res, n)
}
