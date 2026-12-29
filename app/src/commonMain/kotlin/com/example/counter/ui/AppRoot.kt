package com.example.counter.ui

import com.example.counter.platform.Prefs

import com.example.counter.cloud.Cloud
import com.example.counter.cloud.GroupsPage
import com.example.counter.cloud.InboxSheet
import com.example.counter.cloud.LoginGate

import org.jetbrains.compose.resources.StringResource

import com.example.counter.res.Res
import com.example.counter.res.*

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.counter.ui.theme.LineColor
import com.example.counter.ui.theme.TextPrimary
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.counter.platform.stringResource
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Surface
import com.example.counter.CounterScreen
import com.example.counter.ui.theme.CardBackground
import com.example.counter.ui.theme.DarkBackground
import com.example.counter.ui.theme.GoldYellow
import com.example.counter.ui.theme.PrimaryNeon
import com.example.counter.ui.theme.TextSecondary

/** Alt menü: Zikir (sayaç, açılışta seçili) ve Görevler. İleride Gruplar da buraya gelecek. */
enum class AppTab(val labelRes: StringResource) {
    COUNTER(Res.string.nav_counter),
    TASKS(Res.string.nav_tasks),
    GROUPS(Res.string.nav_groups);

    companion object {
        /** Bu platformda gösterilen sekmeler (gruplar sadece desteklenen yerde). */
        val visible: List<AppTab> get() = if (Cloud.groupsAvailable) entries else listOf(COUNTER, TASKS)
    }
}

private const val PREFS_NAME = "counter_prefs"
private const val KEY_ACTIVE_TASK = "active_task_id"

/**
 * Uygulamanın iskeleti.
 * [openTaskRequest]: bildirime dokunulunca gelen görev kimliği; sayaç o görevle açılır.
 */
@Composable
fun AppRoot(
    openTaskRequest: String?,
    onOpenTaskHandled: () -> Unit,
    joinCodeRequest: String? = null,
    onJoinCodeHandled: () -> Unit = {}
) {

    // Sayfalar yana kaydırılarak da değişir (Zikir ⇄ Görevler ⇄ Gruplar)
    val pagerState = rememberPagerState(pageCount = { AppTab.visible.size })
    val tab = AppTab.visible[pagerState.currentPage]
    val pageScope = rememberCoroutineScope()
    fun goTo(t: AppTab) { pageScope.launch { pagerState.animateScrollToPage(AppTab.visible.indexOf(t).coerceAtLeast(0)) } }
    // Şu an hangi görev için zikir çekiliyor (uygulama kapanınca da hatırlanır)
    var activeTaskId by rememberSaveable { mutableStateOf(Prefs.getString(PREFS_NAME, KEY_ACTIVE_TASK)) }

    fun setActiveTask(id: String?) {
        activeTaskId = id
        Prefs.putString(PREFS_NAME, KEY_ACTIVE_TASK, id)
    }

    // Davet linkinden gelen kod: Gruplar sekmesini aç, katılma penceresi kodla gelsin
    var pendingJoinCode by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(joinCodeRequest) {
        if (joinCodeRequest != null) {
            pendingJoinCode = joinCodeRequest
            pagerState.scrollToPage(AppTab.visible.indexOf(AppTab.GROUPS).coerceAtLeast(0))
            onJoinCodeHandled()
        }
    }

    LaunchedEffect(openTaskRequest) {
        if (openTaskRequest != null) {
            setActiveTask(openTaskRequest)
            pagerState.scrollToPage(AppTab.visible.indexOf(AppTab.COUNTER).coerceAtLeast(0))
            onOpenTaskHandled()
        }
    }

    // Yönlendirme ipuçları (ilk açılış oku + 3. gün grup ipucu)
    LaunchedEffect(Unit) {
        val used = Prefs.getString(PREFS_NAME, KEY_ACTIVE_TASK) != null ||
            Prefs.getString(PREFS_NAME, "dhikr_id") != null ||
            com.example.counter.tasks.TaskRepository.all().isNotEmpty()
        com.example.counter.Onboarding.start(used)
    }
    LaunchedEffect(tab) {
        if (tab == AppTab.GROUPS) com.example.counter.Onboarding.groupDone()
        if (tab == AppTab.TASKS) com.example.counter.Onboarding.tasksDone()
    }

    // Bildirim izni: giriş ekranı geçilince bir kere sorulur (Android 13+)
    val choiceDone = Cloud.choiceDone.value

    // Giriş ekranı: ilk açılışta (ya da menüden "Hesap ekle")
    if (Cloud.available && (!choiceDone || Cloud.showLogin.value)) {
        LoginGate(fromMenu = choiceDone, onClose = { Cloud.showLogin.value = false })
        return
    }

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val menuScope = rememberCoroutineScope()
    val openMenu: () -> Unit = { menuScope.launch { drawerState.open() } }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = drawerState.isOpen,
        drawerContent = { AppMenuDrawer(onClose = { menuScope.launch { drawerState.close() } }) }
    ) {
    Scaffold(
        containerColor = DarkBackground,
        bottomBar = {
            // İnce, sade alt menü: üstte çizgi, küçük ikon + yazı
            Column(
                modifier = Modifier
                    .background(CardBackground)
                    .navigationBarsPadding()
            ) {
                if (com.example.counter.Onboarding.tasksHint.value && tab != AppTab.TASKS) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Surface(
                            onClick = { com.example.counter.Onboarding.tasksDone(); goTo(AppTab.TASKS) },
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
                            color = TextPrimary
                        ) {
                            Text(
                                text = stringResource(Res.string.onboarding_tasks) + " ›",
                                color = CardBackground,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                } else
                if (com.example.counter.Onboarding.groupHint.value && AppTab.GROUPS in AppTab.visible &&
                    tab != AppTab.GROUPS && com.example.counter.group.GroupRepository.joinedIds.isEmpty()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(end = 14.dp, bottom = 6.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Surface(
                            onClick = { com.example.counter.Onboarding.groupDone(); goTo(AppTab.GROUPS) },
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
                            color = TextPrimary
                        ) {
                            Text(
                                text = stringResource(Res.string.onboarding_group) + " ›",
                                color = CardBackground,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
                HorizontalDivider(color = LineColor, thickness = 1.dp)
                Row(modifier = Modifier.fillMaxWidth().height(52.dp)) {
                    AppTab.visible.forEach { item ->
                        val selected = item == tab
                        val tint = if (selected) PrimaryNeon else TextSecondary
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable { goTo(item) },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = when (item) {
                                    AppTab.COUNTER -> Icons.Default.TouchApp
                                    AppTab.TASKS -> Icons.Default.TaskAlt
                                    AppTab.GROUPS -> Icons.Default.Groups
                                },
                                contentDescription = null,
                                tint = tint,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(item.labelRes),
                                fontSize = 11.sp,
                                color = tint,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        HorizontalPager(state = pagerState, key = { it }) { page ->
        when (AppTab.visible[page]) {
            AppTab.COUNTER -> CounterScreen(
                modifier = Modifier.padding(innerPadding),
                onOpenMenu = openMenu,
                activeTaskId = activeTaskId,
                onActiveTaskChange = { setActiveTask(it) },
                onCreateTask = { goTo(AppTab.TASKS) }
            )
            AppTab.TASKS -> TasksScreen(
                modifier = Modifier.padding(innerPadding),
                onOpenMenu = openMenu,
                onStartTask = { task ->
                    setActiveTask(task.id)
                    goTo(AppTab.COUNTER)
                }
            )
            AppTab.GROUPS -> GroupsPage(
                modifier = Modifier.padding(innerPadding),
                onOpenMenu = openMenu,
                incomingCode = pendingJoinCode,
                onIncomingHandled = { pendingJoinCode = null },
                onStartTask = { task ->
                    setActiveTask(task.id)
                    goTo(AppTab.COUNTER)
                }
            )
        }
        }
    }
    }
    // Linkle gelen zikir daveti: sıfırdan, görev olarak başlar
    com.example.counter.ShareInvite.pending.value?.let { inv ->
        InviteDialog(
            invite = inv,
            onDismiss = { com.example.counter.ShareInvite.pending.value = null },
            onStarted = { id ->
                com.example.counter.ShareInvite.pending.value = null
                setActiveTask(id)
                goTo(AppTab.COUNTER)
            }
        )
    }

    // Mağaza yorumu daveti (birkaç görev tamamlanınca)
    if (com.example.counter.ReviewPrompt.show.value) ReviewDialog()

    // Duyurular (menüden ya da bildirime dokununca)
    if (Cloud.inboxOpen.value) {
        InboxSheet(onClose = { Cloud.inboxOpen.value = false })
    }
}


@Composable
private fun ReviewDialog() {
    androidx.compose.ui.window.Dialog(onDismissRequest = { com.example.counter.ReviewPrompt.later() }) {
        Surface(shape = androidx.compose.foundation.shape.RoundedCornerShape(28.dp), color = CardBackground) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(start = 22.dp, end = 22.dp, top = 26.dp, bottom = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(5) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = com.example.counter.ui.theme.GoldYellow, modifier = Modifier.size(34.dp))
                    }
                }
                androidx.compose.foundation.layout.Spacer(Modifier.height(14.dp))
                Text(stringResource(Res.string.review_title), color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 22.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.fillMaxWidth())
                androidx.compose.foundation.layout.Spacer(Modifier.height(10.dp))
                Text(stringResource(Res.string.review_text), color = TextSecondary, fontSize = 15.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.fillMaxWidth())
                androidx.compose.foundation.layout.Spacer(Modifier.height(20.dp))
                androidx.compose.material3.Button(
                    onClick = { com.example.counter.ReviewPrompt.rate() },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(50),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = PrimaryNeon, contentColor = com.example.counter.ui.theme.OnAccent
                    )
                ) {
                    Text(stringResource(Res.string.review_yes), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                androidx.compose.material3.TextButton(onClick = { com.example.counter.ReviewPrompt.later() }) {
                    Text(stringResource(Res.string.review_later), color = TextSecondary)
                }
            }
        }
    }
}
