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
import org.jetbrains.compose.resources.stringResource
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
                onActiveTaskChange = { setActiveTask(it) }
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
    androidx.compose.material3.AlertDialog(
        onDismissRequest = { com.example.counter.ReviewPrompt.later() },
        icon = {
            Surface(shape = androidx.compose.foundation.shape.CircleShape, color = com.example.counter.ui.theme.SoftFill, modifier = Modifier.size(56.dp)) {
                androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = com.example.counter.ui.theme.GoldYellow, modifier = Modifier.size(30.dp))
                }
            }
        },
        title = {
            Text(stringResource(Res.string.review_title), color = TextPrimary, fontWeight = FontWeight.Bold,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.fillMaxWidth())
        },
        text = {
            Text(stringResource(Res.string.review_text), color = TextSecondary, fontSize = 15.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.fillMaxWidth())
        },
        confirmButton = {
            androidx.compose.material3.TextButton(onClick = { com.example.counter.ReviewPrompt.rate() }) {
                Text(stringResource(Res.string.review_yes), color = PrimaryNeon, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = { com.example.counter.ReviewPrompt.later() }) {
                Text(stringResource(Res.string.review_later), color = TextSecondary)
            }
        },
        containerColor = CardBackground
    )
}
