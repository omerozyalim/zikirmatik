package com.example.counter.ui

import com.example.counter.platform.formatNumber
import com.example.counter.platform.shareText
import org.jetbrains.compose.resources.pluralStringResource

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext

import org.jetbrains.compose.resources.StringResource

import com.example.counter.platform.showToast
import com.example.counter.platform.appVersionName
import org.jetbrains.compose.resources.getString

import com.example.counter.res.Res
import com.example.counter.res.*

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.counter.group.GroupInfo
import com.example.counter.group.GroupMember
import com.example.counter.group.GroupTask
import com.example.counter.group.GroupRepository
import com.example.counter.tasks.DhikrTask
import com.example.counter.tasks.TaskPeriod
import com.example.counter.tasks.TaskRepository
import com.example.counter.tasks.taskTitle
import com.example.counter.ui.theme.CardBackground
import com.example.counter.ui.theme.DarkBackground
import com.example.counter.ui.theme.LineColor
import com.example.counter.ui.theme.OnAccent
import com.example.counter.ui.theme.PrimaryNeon
import com.example.counter.ui.theme.TextPrimary
import com.example.counter.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedBorderColor = PrimaryNeon,
    unfocusedBorderColor = LineColor,
    cursorColor = PrimaryNeon,
    focusedPlaceholderColor = TextSecondary,
    unfocusedPlaceholderColor = TextSecondary
)

@Composable
private fun periodTargetLabel(period: TaskPeriod, target: Int): String {
    return stringResource(
        when (period) {
            TaskPeriod.DAILY -> Res.string.task_target_daily
            TaskPeriod.WEEKLY -> Res.string.task_target_weekly
            TaskPeriod.MONTHLY -> Res.string.task_target_monthly
        },
        formatNumber(target)
    )
}

/** Gruptaki zikrin kısa açıklaması: normalde "her gün 100", hatimde "Hatim · 64.210 / 70.000". */
@Composable
private fun groupTaskLabel(gt: GroupTask): String {
    if (!gt.hatim) return periodTargetLabel(gt.period, gt.target)
    return stringResource(Res.string.hatim_title) + " · " +
        stringResource(Res.string.hatim_progress, formatNumber(gt.totalCount.coerceAtMost(gt.target.toLong())), formatNumber(gt.target))
}


/** Her gruba özel davet linki (grubun kendi koduyla). */
fun groupInviteLink(code: String) = "https://zikirmatik-f05b2.web.app/j/$code"

/** Grubun davet mesajını (link + kod) paylaşım penceresiyle gönderir. */
suspend fun shareGroupInvite(name: String, code: String) {
    shareText(getString(Res.string.group_share_text, name, code, groupInviteLink(code)))
}

/** "Gruplar" sekmesi: kur, koda katıl, gruplarım. */
@Composable
fun GroupsScreen(
    modifier: Modifier = Modifier,
    onOpenMenu: () -> Unit = {},
    incomingCode: String? = null,
    onIncomingHandled: () -> Unit = {},
    onStartTask: (DhikrTask) -> Unit
) {
    val scope = rememberCoroutineScope()

    var userName by remember { mutableStateOf(GroupRepository.userName()) }
    val groupIds = GroupRepository.joinedIds
    val infos = GroupRepository.groups
    val allTasks = GroupRepository.groupTasks

    var showCreate by remember { mutableStateOf(false) }
    var showJoin by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var openGroupId by remember { mutableStateOf<String?>(null) }
    var pendingAction by remember { mutableStateOf<String?>(null) } // isim girilince açılacak: "create" / "join"
    var shareAfterCreate by remember { mutableStateOf<String?>(null) }
    var addTaskToGroup by remember { mutableStateOf<String?>(null) }
    var confirmDeleteAccount by remember { mutableStateOf(false) }
    var editingGroupTask by remember { mutableStateOf<GroupTask?>(null) }

    // Davet linkiyle gelindiyse: kod hazır, katılma penceresi açılır (isim yoksa önce isim)
    var prefillCode by remember { mutableStateOf("") }
    LaunchedEffect(incomingCode) {
        if (incomingCode != null) {
            prefillCode = incomingCode
            if (userName.isNullOrBlank()) pendingAction = "join" else showJoin = true
            onIncomingHandled()
        }
    }

    fun needName(action: String): Boolean {
        if (userName.isNullOrBlank()) {
            pendingAction = action
            return true
        }
        return false
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 4.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                MenuButton(onOpenMenu)
                Column {
                    Text(
                        text = stringResource(Res.string.groups_title),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(Res.string.groups_subtitle), fontSize = 13.sp, color = TextSecondary, lineHeight = 18.sp,
                        // satırlar dengeli bölünsün, tek kelime alt satırda yalnız kalmasın
                        style = androidx.compose.ui.text.TextStyle(lineBreak = androidx.compose.ui.text.style.LineBreak.Paragraph)
                    )
                }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { if (!needName("create")) showCreate = true },
                        shape = RoundedCornerShape(AppStyle.ButtonRadius),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon, contentColor = OnAccent),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text(stringResource(Res.string.groups_create), fontWeight = FontWeight.Bold) }
                    OutlinedButton(
                        onClick = { if (!needName("join")) showJoin = true },
                        shape = RoundedCornerShape(AppStyle.ButtonRadius),
                        border = BorderStroke(1.dp, PrimaryNeon),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryNeon),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text(stringResource(Res.string.groups_join), fontWeight = FontWeight.Bold) }
                }
            }
            if (busy) {
                item {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = PrimaryNeon, modifier = Modifier.size(28.dp))
                    }
                }
            }
            if (groupIds.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(AppStyle.CardRadius),
                        color = CardBackground,
                        border = BorderStroke(1.dp, LineColor),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Groups, null, tint = PrimaryNeon, modifier = Modifier.size(36.dp))
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = stringResource(Res.string.groups_empty),
                                fontSize = 14.sp,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
            items(groupIds.toList(), key = { it }) { id ->
                val info = infos[id]
                if (info != null) {
                    GroupCard(info = info, tasks = allTasks[id].orEmpty(), onClick = { openGroupId = id })
                }
            }
            item {
                Text(
                    text = stringResource(Res.string.group_privacy_note),
                    fontSize = 12.sp,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                )
            }
        }
    }

    // Hesabı ve verileri silme (Google Play şartı)
    if (confirmDeleteAccount) {
        AlertDialog(
            onDismissRequest = { confirmDeleteAccount = false },
            title = { Text(stringResource(Res.string.account_delete), color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = { Text(stringResource(Res.string.account_delete_confirm), color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    confirmDeleteAccount = false
                    busy = true
                    scope.launch {
                        runCatching { GroupRepository.deleteAccount() }
                            .onSuccess {
                                userName = null
                                showToast(getString(Res.string.account_deleted))
                            }
                            .onFailure { showToast(getString(Res.string.network_error)) }
                        busy = false
                    }
                }) { Text(stringResource(Res.string.task_menu_delete), color = PrimaryNeon, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteAccount = false }) { Text(stringResource(Res.string.cancel), color = TextSecondary) }
            },
            containerColor = CardBackground
        )
    }

    // İlk kez: isim sor
    if (pendingAction != null) {
        NameDialog(
            onDismiss = { pendingAction = null },
            onSave = { name ->
                GroupRepository.setUserName(name)
                userName = name
                if (pendingAction == "create") showCreate = true else showJoin = true
                pendingAction = null
            }
        )
    }

    // Grup kur: sadece grup adı
    if (showCreate) {
        CreateGroupDialog(
            onDismiss = { showCreate = false },
            onCreate = { groupName ->
                showCreate = false
                busy = true
                scope.launch {
                    runCatching { GroupRepository.createGroup(groupName) }
                        .onSuccess { id ->
                            openGroupId = id
                            shareAfterCreate = id
                            showToast(getString(Res.string.group_created))
                        }.onFailure { showToast(getString(Res.string.network_error)) }
                    busy = false
                }
            }
        )
    }

    // Gruba yeni zikir ekle (sadece grubu kuran)
    addTaskToGroup?.let { gid ->
        TaskEditorSheet(
            initial = null,
            title = stringResource(Res.string.group_add_dhikr),
            saveLabel = stringResource(Res.string.group_add_dhikr),
            onDismiss = { addTaskToGroup = null },
            onSave = { presetId, customName, target, period, duration, reminder ->
                addTaskToGroup = null
                scope.launch {
                    runCatching {
                        GroupRepository.addGroupTask(
                            gid, GroupRepository.TaskFields(presetId, customName, target, period, duration, reminder)
                        )
                    }.onSuccess { showToast(getString(Res.string.group_dhikr_added)) }
                        .onFailure { showToast(getString(Res.string.network_error)) }
                }
            }
        )
    }

    // Gruptaki zikri düzenle (yöneticiler)
    editingGroupTask?.let { gt ->
        TaskEditorSheet(
            initial = gt.asTask(),
            title = stringResource(Res.string.group_edit_dhikr),
            onDismiss = { editingGroupTask = null },
            onSave = { presetId, customName, target, period, duration, reminder ->
                editingGroupTask = null
                scope.launch {
                    runCatching {
                        GroupRepository.updateGroupTask(
                            gt.groupId, gt,
                            GroupRepository.TaskFields(presetId, customName, target, period, duration, reminder)
                        )
                    }.onSuccess { showToast(getString(Res.string.group_dhikr_updated)) }
                        .onFailure { showToast(getString(Res.string.network_error)) }
                }
            }
        )
    }

    if (showJoin) {
        JoinDialog(
            initialCode = prefillCode,
            onDismiss = { showJoin = false; prefillCode = "" },
            onJoin = { code ->
                showJoin = false
                prefillCode = ""
                busy = true
                scope.launch {
                    runCatching { GroupRepository.joinByCode(code) }
                        .onSuccess { result ->
                            when (result) {
                                is GroupRepository.JoinResult.Joined -> {
                                    openGroupId = result.groupId
                                    showToast(getString(Res.string.join_success))
                                }
                                GroupRepository.JoinResult.NotFound -> showToast(getString(Res.string.join_not_found))
                                GroupRepository.JoinResult.AlreadyMember -> showToast(getString(Res.string.join_already))
                                GroupRepository.JoinResult.Requested -> showToast(getString(Res.string.join_requested))
                            }
                        }
                        .onFailure { showToast(getString(Res.string.network_error)) }
                    busy = false
                }
            }
        )
    }

    // Yeni kurulan grubun bilgisi gelince davet penceresini kendiliğinden aç
    val newInfo = shareAfterCreate?.let { infos[it] }
    LaunchedEffect(newInfo) {
        if (newInfo != null) {
            scope.launch { shareGroupInvite(newInfo.name, newInfo.code) }
            shareAfterCreate = null
        }
    }

    openGroupId?.let { id ->
        val info = infos[id]
        if (info != null && addTaskToGroup == null && editingGroupTask == null) {
            GroupDetailSheet(
                info = info,
                tasks = allTasks[id].orEmpty(),
                onDismiss = { openGroupId = null },
                onStart = { gt ->
                    TaskRepository.findByGroupTask(id, gt.id)?.let { task ->
                        openGroupId = null
                        onStartTask(task)
                    }
                },
                onAddDhikr = { addTaskToGroup = id },
                onEditDhikr = { gt -> editingGroupTask = gt },
                onRemoveDhikr = { gt ->
                    scope.launch {
                        runCatching { GroupRepository.removeGroupTask(id, gt) }
                            .onFailure { showToast(getString(Res.string.network_error)) }
                    }
                },
                onRemoveMember = { uid ->
                    scope.launch {
                        runCatching { GroupRepository.removeMember(id, uid) }
                            .onFailure { showToast(getString(Res.string.network_error)) }
                    }
                },
                onRename = { newName ->
                    scope.launch {
                        runCatching { GroupRepository.renameGroup(id, newName) }
                            .onFailure { showToast(getString(Res.string.network_error)) }
                    }
                },
                onSetAdmin = { uid, admin ->
                    scope.launch {
                        runCatching { GroupRepository.setAdmin(id, uid, admin) }
                            .onFailure { showToast(getString(Res.string.network_error)) }
                    }
                },
                onLeaveOrDelete = { isOwner ->
                    openGroupId = null
                    busy = true
                    scope.launch {
                        runCatching {
                            if (isOwner) GroupRepository.deleteGroup(id) else GroupRepository.leaveGroup(id)
                        }.onFailure { showToast(getString(Res.string.network_error)) }
                        busy = false
                    }
                }
            )
        }
    }
}

@Composable
private fun GroupCard(info: GroupInfo, tasks: List<GroupTask>, onClick: () -> Unit) {
    val isOwner = info.ownerId == GroupRepository.uid
    Surface(
        shape = RoundedCornerShape(AppStyle.CardRadius),
        color = CardBackground,
        border = BorderStroke(1.dp, LineColor),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = info.name,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            // Gruptaki zikirler alt alta
            tasks.forEach { gt ->
                Text(
                    text = "• " + taskTitle(gt.asTask()) + " — " + groupTaskLabel(gt),
                    fontSize = 13.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(Res.string.group_total, formatNumber(tasks.sumOf { it.totalCount })),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = PrimaryNeon
            )
            Text(
                text = if (isOwner) stringResource(Res.string.group_owner_me)
                else stringResource(Res.string.group_owner, info.ownerName),
                fontSize = 12.sp,
                color = TextSecondary
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GroupDetailSheet(
    info: GroupInfo,
    tasks: List<GroupTask>,
    onDismiss: () -> Unit,
    onStart: (GroupTask) -> Unit,
    onAddDhikr: () -> Unit,
    onEditDhikr: (GroupTask) -> Unit,
    onRemoveDhikr: (GroupTask) -> Unit,
    onSetAdmin: (uid: String, admin: Boolean) -> Unit,
    onRename: (String) -> Unit,
    onRemoveMember: (uid: String) -> Unit,
    onLeaveOrDelete: (isOwner: Boolean) -> Unit
) {
    val members = remember { mutableStateListOf<GroupMember>() }
    val me = GroupRepository.uid
    val isOwner = info.ownerId == me
    // Üyeleri ve kimin tamamladığını sadece kurucu ve yöneticiler görür
    val isAdmin = info.isAdmin(me)
    var confirm by remember { mutableStateOf(false) }
    var deleteTask by remember { mutableStateOf<GroupTask?>(null) }
    var renaming by remember { mutableStateOf(false) }
    var kickMember by remember { mutableStateOf<GroupMember?>(null) }
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    var showHatimStart by remember { mutableStateOf(false) }
    var sharesTask by remember { mutableStateOf<GroupTask?>(null) }
    var redistributeTask by remember { mutableStateOf<GroupTask?>(null) }

    val requests = remember { mutableStateListOf<GroupRepository.JoinRequest>() }
    DisposableEffect(info.id, isAdmin) {
        val reg = if (isAdmin) {
            GroupRepository.listenMembers(info.id) { list -> members.clear(); members.addAll(list) }
        } else null
        val reqReg = if (isAdmin) {
            GroupRepository.listenRequests(info.id) { list -> requests.clear(); requests.addAll(list) }
        } else null
        onDispose { reg?.remove(); reqReg?.remove() }
    }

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
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    info.name,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f, fill = false)
                )
                // Yöneticiler grup adını değiştirebilir
                if (isAdmin) {
                    IconButton(onClick = { renaming = true }) {
                        Icon(Icons.Default.Edit, contentDescription = stringResource(Res.string.group_rename), tint = TextSecondary, modifier = Modifier.size(20.dp))
                    }
                }
            }
            Text(
                text = if (isOwner) stringResource(Res.string.group_owner_me)
                else stringResource(Res.string.group_owner, info.ownerName),
                fontSize = 13.sp,
                color = TextSecondary
            )

            // Gruptaki zikirler: her biri için grup toplamı, kaç kişi tamamladı ve Başla
            EditorLabel(stringResource(Res.string.group_dhikrs))
            tasks.forEach { gt ->
                if (gt.hatim) {
                    HatimGroupCard(
                        gt = gt,
                        isAdmin = isAdmin,
                        members = members,
                        onStart = { onStart(gt) },
                        onRedistribute = { redistributeTask = gt },
                        onEditShares = { sharesTask = gt },
                        onDelete = { deleteTask = gt }
                    )
                    return@forEach
                }
                val done = members.count { it.completed(gt) }
                Surface(
                    shape = RoundedCornerShape(AppStyle.CardRadius),
                    color = CardBackground,
                    border = BorderStroke(1.dp, LineColor),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = taskTitle(gt.asTask()),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = periodTargetLabel(gt.period, gt.target),
                                    fontSize = 13.sp,
                                    color = TextSecondary
                                )
                            }
                            if (isAdmin) {
                                IconButton(onClick = { onEditDhikr(gt) }) {
                                    Icon(Icons.Default.Edit, contentDescription = stringResource(Res.string.group_edit_dhikr), tint = TextSecondary)
                                }
                                IconButton(onClick = { deleteTask = gt }) {
                                    Icon(Icons.Default.Delete, contentDescription = stringResource(Res.string.task_menu_delete), tint = TextSecondary)
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = stringResource(Res.string.group_total, formatNumber(gt.totalCount)),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PrimaryNeon
                        )
                        if (isAdmin) {
                            Text(
                                text = stringResource(Res.string.group_done_count, done, members.size),
                                fontSize = 13.sp,
                                color = TextSecondary
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = { onStart(gt) },
                            shape = RoundedCornerShape(AppStyle.ButtonRadius),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon, contentColor = OnAccent),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(stringResource(Res.string.task_start), fontWeight = FontWeight.Bold) }
                    }
                }
            }
            if (tasks.isEmpty()) {
                Text(stringResource(Res.string.group_no_dhikr), fontSize = 14.sp, color = TextSecondary,
                    modifier = Modifier.padding(bottom = 10.dp))
            }
            if (isAdmin) {
                OutlinedButton(
                    onClick = onAddDhikr,
                    shape = RoundedCornerShape(AppStyle.ButtonRadius),
                    border = BorderStroke(1.dp, PrimaryNeon),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryNeon),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(Res.string.group_add_dhikr), fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
                // Hatim: toplam sayı üyelere bölüştürülür
                OutlinedButton(
                    onClick = { showHatimStart = true },
                    shape = RoundedCornerShape(AppStyle.ButtonRadius),
                    border = BorderStroke(1.dp, PrimaryNeon),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryNeon),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.AutoStories, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(Res.string.hatim_start), fontWeight = FontWeight.Bold)
                }
            }

            // Katılma istekleri (atılanlar ya da onaylı grup): yönetici kabul eder / reddeder
            if (isAdmin && requests.isNotEmpty()) {
                EditorLabel(stringResource(Res.string.group_requests))
                Surface(
                    shape = RoundedCornerShape(AppStyle.CardRadius),
                    color = CardBackground,
                    border = BorderStroke(1.dp, PrimaryNeon.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        requests.forEachIndexed { i, r ->
                            if (i > 0) HorizontalDivider(color = LineColor)
                            Row(
                                modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(r.name.ifBlank { "?" }, fontSize = 15.sp, color = TextPrimary)
                                    if (r.uid in info.banned) {
                                        Text(stringResource(Res.string.group_request_was_kicked), fontSize = 12.sp, color = TextSecondary)
                                    }
                                }
                                TextButton(onClick = {
                                    scope.launch {
                                        runCatching { GroupRepository.rejectRequest(info.id, r) }
                                            .onFailure { showToast(getString(Res.string.network_error)) }
                                    }
                                }) { Text(stringResource(Res.string.group_request_reject), color = TextSecondary, fontSize = 13.sp) }
                                TextButton(onClick = {
                                    scope.launch {
                                        runCatching { GroupRepository.approveRequest(info.id, r) }
                                            .onFailure { showToast(getString(Res.string.network_error)) }
                                    }
                                }) { Text(stringResource(Res.string.group_request_accept), color = PrimaryNeon, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                            }
                        }
                    }
                }
            }

            // Onaylı katılım ayarı (yöneticiler)
            if (isAdmin) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(Res.string.group_approval_title), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(false to Res.string.group_join_direct, true to Res.string.group_join_approval).forEach { (value, label) ->
                                androidx.compose.material3.FilterChip(
                                    selected = info.approval == value,
                                    onClick = {
                                        if (info.approval != value) scope.launch {
                                            runCatching { GroupRepository.setApproval(info.id, value) }
                                                .onFailure { showToast(getString(Res.string.network_error)) }
                                        }
                                    },
                                    label = { Text(stringResource(label), fontSize = 13.sp) },
                                    colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = PrimaryNeon,
                                        selectedLabelColor = OnAccent,
                                        labelColor = TextSecondary
                                    )
                                )
                            }
                        }
                        Text(stringResource(Res.string.group_approval_desc), fontSize = 12.sp, color = TextSecondary,
                            modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }

            // Üyeler: sadece kurucu ve yöneticiler görür. Herkes için yalnızca tamamladı ✓ / henüz değil ○
            if (isAdmin) {
            EditorLabel(stringResource(Res.string.group_members))
            Surface(
                shape = RoundedCornerShape(AppStyle.CardRadius),
                color = CardBackground,
                border = BorderStroke(1.dp, LineColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    members.forEachIndexed { i, m ->
                        if (i > 0) HorizontalDivider(color = LineColor)
                        val allDone = tasks.isNotEmpty() && tasks.all { m.completed(it) }
                        val memberIsOwner = m.uid == info.ownerId
                        val memberIsAdmin = m.uid in info.admins
                        Row(
                            modifier = Modifier.padding(start = 16.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = m.name + if (m.uid == me) " " + stringResource(Res.string.group_you) else "",
                                    fontSize = 15.sp,
                                    color = TextPrimary
                                )
                                if (memberIsOwner || memberIsAdmin) {
                                    Text(
                                        text = stringResource(if (memberIsOwner) Res.string.group_role_owner else Res.string.group_role_admin),
                                        fontSize = 12.sp,
                                        color = PrimaryNeon
                                    )
                                }
                            }
                            // Kurucu ve yöneticiler: diğer üyeleri yönetici yapar / yöneticiliğini alır
                            if (isAdmin && !memberIsOwner && m.uid != me) {
                                TextButton(onClick = { onSetAdmin(m.uid, !memberIsAdmin) }) {
                                    Text(
                                        text = stringResource(if (memberIsAdmin) Res.string.group_remove_admin else Res.string.group_make_admin),
                                        fontSize = 12.sp,
                                        color = if (memberIsAdmin) TextSecondary else PrimaryNeon
                                    )
                                }
                            }
                            // Yöneticiler kurucu dışındaki üyeleri gruptan çıkarabilir
                            if (isAdmin && !memberIsOwner && m.uid != me) {
                                IconButton(onClick = { kickMember = m }) {
                                    Icon(
                                        Icons.Default.PersonRemove,
                                        contentDescription = stringResource(Res.string.group_kick),
                                        tint = TextSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Icon(
                                imageVector = if (allDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (allDone) PrimaryNeon else LineColor,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
            }

            // Davet: bu gruba özel link + kod
            EditorLabel(stringResource(Res.string.group_invite_section))
            Surface(
                shape = RoundedCornerShape(AppStyle.CardRadius),
                color = CardBackground,
                border = BorderStroke(1.dp, LineColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        text = groupInviteLink(info.code).removePrefix("https://"),
                        fontSize = 15.sp,
                        fontFamily = FontFamily.Monospace,
                        color = PrimaryNeon,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(Res.string.group_code_label) + ": " + info.code,
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(groupInviteLink(info.code)))
                                scope.launch { showToast(getString(Res.string.group_link_copied)) }
                            },
                            shape = RoundedCornerShape(AppStyle.ButtonRadius),
                            border = BorderStroke(1.dp, PrimaryNeon),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryNeon),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.ContentCopy, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(Res.string.group_copy_link), fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { scope.launch { shareGroupInvite(info.name, info.code) } },
                            shape = RoundedCornerShape(AppStyle.ButtonRadius),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon, contentColor = OnAccent),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Share, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(Res.string.group_invite), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            TextButton(onClick = { confirm = true }, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(if (isOwner) Res.string.group_delete else Res.string.group_leave),
                    color = TextSecondary
                )
            }
        }
    }

    if (showHatimStart) {
        HatimStartSheet(
            memberCount = members.size,
            onDismiss = { showHatimStart = false },
            onStart = { presetId, customName, total, days ->
                showHatimStart = false
                val snapshot = members.toList()
                scope.launch {
                    runCatching {
                        GroupRepository.startHatim(info.id, presetId, customName, total, days, 21 * 60, snapshot)
                    }.onSuccess { showToast(getString(Res.string.hatim_started)) }
                        .onFailure { showToast(getString(Res.string.network_error)) }
                }
            }
        )
    }

    sharesTask?.let { gt ->
        HatimSharesDialog(
            task = gt,
            members = members.toList(),
            onDismiss = { sharesTask = null },
            onSave = { shares ->
                sharesTask = null
                scope.launch {
                    runCatching { GroupRepository.setHatimShares(gt, shares) }
                        .onSuccess { showToast(getString(Res.string.hatim_shares_saved)) }
                        .onFailure { showToast(getString(Res.string.network_error)) }
                }
            }
        )
    }

    redistributeTask?.let { gt ->
        val (remaining, people) = redistributePreview(gt, members.toList())
        AlertDialog(
            onDismissRequest = { redistributeTask = null },
            title = { Text(stringResource(Res.string.hatim_redistribute), color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text(stringResource(Res.string.hatim_redistribute_confirm, formatNumber(remaining), people), color = TextSecondary)
                    if (people > 0 && remaining > 0) {
                        Spacer(Modifier.height(8.dp))
                        Text(hatimSplitSummary(remaining, people), color = PrimaryNeon, fontWeight = FontWeight.SemiBold)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    redistributeTask = null
                    val snapshot = members.toList()
                    scope.launch {
                        runCatching { GroupRepository.redistributeHatim(gt, snapshot) }
                            .onSuccess { showToast(getString(Res.string.hatim_redistributed)) }
                            .onFailure { showToast(getString(Res.string.network_error)) }
                    }
                }, enabled = remaining > 0) {
                    Text(stringResource(Res.string.hatim_redistribute), color = PrimaryNeon, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { redistributeTask = null }) { Text(stringResource(Res.string.cancel), color = TextSecondary) }
            },
            containerColor = CardBackground
        )
    }

    kickMember?.let { m ->
        AlertDialog(
            onDismissRequest = { kickMember = null },
            text = { Text(stringResource(Res.string.group_kick_confirm, m.name), color = TextPrimary) },
            confirmButton = {
                TextButton(onClick = { kickMember = null; onRemoveMember(m.uid) }) {
                    Text(stringResource(Res.string.group_kick), color = PrimaryNeon, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { kickMember = null }) { Text(stringResource(Res.string.cancel), color = TextSecondary) }
            },
            containerColor = CardBackground
        )
    }

    if (renaming) {
        var newName by remember { mutableStateOf(info.name) }
        AlertDialog(
            onDismissRequest = { renaming = false },
            title = { Text(stringResource(Res.string.group_rename), color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it.take(40) },
                    label = { Text(stringResource(Res.string.group_name_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    colors = fieldColors()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { renaming = false; onRename(newName) },
                    enabled = newName.isNotBlank() && newName.trim() != info.name
                ) { Text(stringResource(Res.string.save), color = PrimaryNeon, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { renaming = false }) { Text(stringResource(Res.string.cancel), color = TextSecondary) }
            },
            containerColor = CardBackground
        )
    }

    deleteTask?.let { gt ->
        AlertDialog(
            onDismissRequest = { deleteTask = null },
            text = { Text(stringResource(Res.string.group_delete_dhikr_confirm), color = TextPrimary) },
            confirmButton = {
                TextButton(onClick = { deleteTask = null; onRemoveDhikr(gt) }) {
                    Text(stringResource(Res.string.task_menu_delete), color = PrimaryNeon, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTask = null }) { Text(stringResource(Res.string.cancel), color = TextSecondary) }
            },
            containerColor = CardBackground
        )
    }

    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            text = {
                Text(
                    stringResource(if (isOwner) Res.string.group_delete_confirm else Res.string.group_leave_confirm),
                    color = TextPrimary
                )
            },
            confirmButton = {
                TextButton(onClick = { confirm = false; onLeaveOrDelete(isOwner) }) {
                    Text(
                        stringResource(if (isOwner) Res.string.group_delete else Res.string.group_leave),
                        color = PrimaryNeon,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { confirm = false }) { Text(stringResource(Res.string.cancel), color = TextSecondary) }
            },
            containerColor = CardBackground
        )
    }
}

@Composable
private fun CreateGroupDialog(onDismiss: () -> Unit, onCreate: (String) -> Unit) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.groups_create), color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(40) },
                    label = { Text(stringResource(Res.string.group_name_label)) },
                    placeholder = { Text(stringResource(Res.string.group_name_hint)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    colors = fieldColors()
                )
                Spacer(Modifier.height(8.dp))
                Text(stringResource(Res.string.group_create_hint), fontSize = 13.sp, color = TextSecondary)
                Spacer(Modifier.height(8.dp))
                Text(stringResource(Res.string.group_privacy_info), fontSize = 12.sp, color = TextSecondary)
            }
        },
        confirmButton = {
            TextButton(onClick = { onCreate(name.trim()) }, enabled = name.isNotBlank()) {
                Text(stringResource(Res.string.group_create_button), color = PrimaryNeon, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(Res.string.cancel), color = TextSecondary) }
        },
        containerColor = CardBackground
    )
}

@Composable
private fun NameDialog(onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.name_title), color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text(stringResource(Res.string.name_desc), color = TextSecondary, fontSize = 14.sp)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(30) },
                    placeholder = { Text(stringResource(Res.string.name_hint)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    colors = fieldColors()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(name.trim()) }, enabled = name.isNotBlank()) {
                Text(stringResource(Res.string.save), color = PrimaryNeon, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(Res.string.cancel), color = TextSecondary) }
        },
        containerColor = CardBackground
    )
}

@Composable
private fun JoinDialog(initialCode: String = "", onDismiss: () -> Unit, onJoin: (String) -> Unit) {
    var code by remember { mutableStateOf(initialCode) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.join_title), color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column {
            OutlinedTextField(
                value = code,
                onValueChange = { new -> code = new.filter { it.isLetterOrDigit() }.uppercase().take(6) },
                placeholder = { Text(stringResource(Res.string.join_hint)) },
                singleLine = true,
                textStyle = androidx.compose.ui.text.TextStyle(
                    fontFamily = FontFamily.Monospace, fontSize = 22.sp, letterSpacing = 4.sp
                ),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                colors = fieldColors()
            )
            Spacer(Modifier.height(8.dp))
            Text(stringResource(Res.string.group_privacy_info), fontSize = 12.sp, color = TextSecondary)
            }
        },
        confirmButton = {
            TextButton(onClick = { onJoin(code) }, enabled = code.length == 6) {
                Text(stringResource(Res.string.join_button), color = PrimaryNeon, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(Res.string.cancel), color = TextSecondary) }
        },
        containerColor = CardBackground
    )
}


/** Grup sayfasında bir hatim: toplam ilerleme, benim payım, yöneticiye dağıtım düğmeleri. */
@Composable
private fun HatimGroupCard(
    gt: GroupTask,
    isAdmin: Boolean,
    members: List<GroupMember>,
    onStart: () -> Unit,
    onRedistribute: () -> Unit,
    onEditShares: () -> Unit,
    onDelete: () -> Unit
) {
    val me = GroupRepository.uid
    val myShare = me?.let { gt.shares[it] }
    val progress = if (gt.target > 0) (gt.totalCount.toFloat() / gt.target).coerceIn(0f, 1f) else 0f
    Surface(
        shape = RoundedCornerShape(AppStyle.CardRadius),
        color = CardBackground,
        border = BorderStroke(1.dp, PrimaryNeon.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = stringResource(Res.string.hatim_title).uppercase(),
                        fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PrimaryNeon, letterSpacing = 1.sp
                    )
                    Text(taskTitle(gt.asTask()), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text(
                        text = stringResource(Res.string.hatim_total_line, formatNumber(gt.target)) +
                            (gt.durationPeriods?.let { " · " + pluralStringResource(Res.plurals.n_days, it, it) } ?: ""),
                        fontSize = 13.sp, color = TextSecondary
                    )
                }
                if (isAdmin) {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = stringResource(Res.string.task_menu_delete), tint = TextSecondary)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { progress },
                color = PrimaryNeon,
                trackColor = LineColor,
                modifier = Modifier.fillMaxWidth().height(6.dp)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (gt.hatimFinished) stringResource(Res.string.hatim_finished_title)
                else stringResource(Res.string.hatim_progress, formatNumber(gt.totalCount), formatNumber(gt.target)),
                fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = PrimaryNeon
            )
            Text(
                text = if (myShare != null) stringResource(Res.string.hatim_my_share, formatNumber(myShare))
                else stringResource(Res.string.hatim_no_share),
                fontSize = 13.sp, color = TextSecondary
            )
            if (isAdmin) {
                Text(
                    text = stringResource(
                        Res.string.group_done_count,
                        members.count { it.completed(gt) && it.hasShare(gt) },
                        members.count { it.hasShare(gt) }
                    ),
                    fontSize = 13.sp, color = TextSecondary
                )
                if (!gt.hatimFinished) {
                    Row {
                        TextButton(onClick = onRedistribute) {
                            Icon(Icons.Default.Refresh, null, tint = PrimaryNeon, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(Res.string.hatim_redistribute), color = PrimaryNeon, fontSize = 13.sp)
                        }
                        TextButton(onClick = onEditShares) {
                            Icon(Icons.Default.Edit, null, tint = PrimaryNeon, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(Res.string.hatim_edit_shares), color = PrimaryNeon, fontSize = 13.sp)
                        }
                    }
                }
            }
            if (myShare != null && !gt.hatimFinished) {
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = onStart,
                    shape = RoundedCornerShape(AppStyle.ButtonRadius),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon, contentColor = OnAccent),
                    modifier = Modifier.fillMaxWidth()
                ) { Text(stringResource(Res.string.task_start), fontWeight = FontWeight.Bold) }
            }
        }
    }
}
