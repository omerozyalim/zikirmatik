package com.example.counter.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.counter.R
import com.example.counter.ui.theme.CardBackground
import com.example.counter.ui.theme.DarkBackground
import com.example.counter.ui.theme.GoldYellow
import com.example.counter.ui.theme.PrimaryNeon
import com.example.counter.ui.theme.TextPrimary
import com.example.counter.ui.theme.TextSecondary

/** Alt menüdeki sekmeler, soldan sağa. */
enum class AppTab(val labelRes: Int) {
    GUIDE(R.string.tab_guide),
    TODAY(R.string.tab_today),
    DHIKR(R.string.tab_dhikr)
}

/**
 * Uygulamanın ana iskeleti: alt menü + seçili sekmenin içeriği.
 * Açılışta Bugün sekmesi seçilidir. Seçim döndürmede korunur.
 */
@Composable
fun MainTabsScaffold(
    dhikrScreen: @Composable (Modifier) -> Unit
) {
    var selected by rememberSaveable { mutableStateOf(AppTab.TODAY) }

    Scaffold(
        containerColor = DarkBackground,
        bottomBar = {
            NavigationBar(containerColor = CardBackground) {
                AppTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = tab == selected,
                        onClick = { selected = tab },
                        icon = {
                            Icon(
                                imageVector = when (tab) {
                                    AppTab.GUIDE -> Icons.Default.MenuBook
                                    AppTab.TODAY -> Icons.Default.WbSunny
                                    AppTab.DHIKR -> Icons.Default.TouchApp
                                },
                                contentDescription = null
                            )
                        },
                        label = {
                            Text(text = stringResource(tab.labelRes), fontSize = 12.sp)
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = GoldYellow,
                            selectedTextColor = GoldYellow,
                            indicatorColor = PrimaryNeon.copy(alpha = 0.25f),
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when (selected) {
            AppTab.GUIDE -> GuideScreen(modifier = contentModifier)
            AppTab.TODAY -> TodayScreen(modifier = contentModifier)
            AppTab.DHIKR -> dhikrScreen(contentModifier)
        }
    }
}

@Composable
private fun PlaceholderScreen(title: String, body: String, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(32.dp)
        ) {
            Text(text = title, fontSize = 22.sp, color = TextPrimary)
            Box(modifier = Modifier.height(8.dp))
            Text(text = body, fontSize = 14.sp, color = TextSecondary)
        }
    }
}
