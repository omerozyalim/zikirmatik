package com.example.counter.ui

import android.content.Context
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp
import com.example.counter.CounterScreen
import com.example.counter.R
import com.example.counter.ui.theme.CardBackground
import com.example.counter.ui.theme.DarkBackground
import com.example.counter.ui.theme.GoldYellow
import com.example.counter.ui.theme.PrimaryNeon
import com.example.counter.ui.theme.TextSecondary

/** Alt menü: Zikir (sayaç, açılışta seçili) ve Görevler. İleride Gruplar da buraya gelecek. */
enum class AppTab(val labelRes: Int) {
    COUNTER(R.string.nav_counter),
    TASKS(R.string.nav_tasks),
    GROUPS(R.string.nav_groups)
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
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) }

    var tab by rememberSaveable { mutableStateOf(AppTab.COUNTER) }
    // Şu an hangi görev için zikir çekiliyor (uygulama kapanınca da hatırlanır)
    var activeTaskId by rememberSaveable { mutableStateOf(prefs.getString(KEY_ACTIVE_TASK, null)) }

    fun setActiveTask(id: String?) {
        activeTaskId = id
        prefs.edit().putString(KEY_ACTIVE_TASK, id).apply()
    }

    // Davet linkinden gelen kod: Gruplar sekmesini aç, katılma penceresi kodla gelsin
    var pendingJoinCode by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(joinCodeRequest) {
        if (joinCodeRequest != null) {
            pendingJoinCode = joinCodeRequest
            tab = AppTab.GROUPS
            onJoinCodeHandled()
        }
    }

    LaunchedEffect(openTaskRequest) {
        if (openTaskRequest != null) {
            setActiveTask(openTaskRequest)
            tab = AppTab.COUNTER
            onOpenTaskHandled()
        }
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
                    AppTab.entries.forEach { item ->
                        val selected = item == tab
                        val tint = if (selected) PrimaryNeon else TextSecondary
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable { tab = item },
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
        when (tab) {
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
                    tab = AppTab.COUNTER
                }
            )
            AppTab.GROUPS -> GroupsScreen(
                modifier = Modifier.padding(innerPadding),
                onOpenMenu = openMenu,
                incomingCode = pendingJoinCode,
                onIncomingHandled = { pendingJoinCode = null },
                onStartTask = { task ->
                    setActiveTask(task.id)
                    tab = AppTab.COUNTER
                }
            )
        }
    }
    }
}
