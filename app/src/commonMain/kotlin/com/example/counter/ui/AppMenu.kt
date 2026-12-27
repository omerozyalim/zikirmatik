package com.example.counter.ui

import com.example.counter.platform.openUrl
import com.example.counter.platform.openStoreReviewPage
import androidx.compose.material.icons.filled.Star
import com.example.counter.tasks.Summary
import org.jetbrains.compose.resources.StringResource

import com.example.counter.cloud.Cloud

import com.example.counter.platform.showToast
import com.example.counter.platform.appVersionName
import com.example.counter.platform.getString

import com.example.counter.res.Res
import com.example.counter.res.*

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.ui.draw.scale
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Translate
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.foundation.layout.Box
import com.example.counter.ui.theme.SoftFill
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.counter.platform.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.automirrored.filled.Logout
import com.example.counter.settings.AppSettings
import com.example.counter.ui.theme.CardBackground
import com.example.counter.ui.theme.DarkBackground
import com.example.counter.ui.theme.LineColor
import com.example.counter.ui.theme.OnAccent
import com.example.counter.ui.theme.PrimaryNeon
import com.example.counter.ui.theme.TextPrimary
import com.example.counter.ui.theme.TextSecondary
import kotlinx.coroutines.launch

const val PRIVACY_URL = "https://zikirmatik-f05b2.web.app/gizlilik.html"

/** Ekran başlıklarının solundaki ☰ butonu. */
@Composable
fun MenuButton(onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Box {
            Icon(Icons.Default.Menu, contentDescription = stringResource(Res.string.menu_title), tint = TextPrimary)
            // Okunmamış duyuru varsa küçük nokta
            if (Cloud.unreadCount > 0) {
                UnreadDot(Modifier.align(Alignment.TopEnd).padding(start = 0.dp))
            }
        }
    }
}


/** ☰ menünün içeriği: profil, görünüm, dil, nasıl kullanılır, geri bildirim, gizlilik, hesap. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppMenuDrawer(onClose: () -> Unit) {
    val scope = rememberCoroutineScope()
    var userName by remember(Cloud.accountLabel.value) { mutableStateOf(Cloud.userName()) }

    var showName by remember { mutableStateOf(false) }
    var showTheme by remember { mutableStateOf(false) }
    var showHowTo by remember { mutableStateOf(false) }
    var showFeedback by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var confirmSignOut by remember { mutableStateOf(false) }

    ModalDrawerSheet(
        drawerContainerColor = DarkBackground,
        // Ekranın yaklaşık %80'i, solda
        modifier = Modifier.fillMaxWidth(0.8f)
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(Res.string.app_name),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f).padding(start = 4.dp)
                )
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, contentDescription = stringResource(Res.string.cd_close), tint = TextSecondary)
                }
            }
            Spacer(Modifier.height(8.dp))

            // Profil kartı: baş harf, ad ve hesap durumu tek yerde
            val displayName = userName?.takeIf { it.isNotBlank() }
            Surface(
                onClick = { showName = true },
                shape = RoundedCornerShape(18.dp),
                color = CardBackground,
                border = androidx.compose.foundation.BorderStroke(1.dp, LineColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = CircleShape, color = PrimaryNeon, modifier = Modifier.size(44.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            if (displayName != null) Text(
                                displayName.first().uppercase(), color = OnAccent, fontSize = 19.sp, fontWeight = FontWeight.Bold
                            ) else Icon(Icons.Default.Person, null, tint = OnAccent, modifier = Modifier.size(22.dp))
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            displayName ?: stringResource(Res.string.menu_profile_empty),
                            fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary, maxLines = 1
                        )
                        Text(
                            if (Cloud.isGuest.value) stringResource(Res.string.menu_guest)
                            else Cloud.accountLabel.value ?: stringResource(Res.string.account_signed_in),
                            fontSize = 12.sp, color = TextSecondary, maxLines = 1
                        )
                    }
                    Icon(Icons.Default.Edit, null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                }
            }

            val unread = Cloud.unreadCount
            MenuGroup(null) {
                MenuRow(Icons.Outlined.Campaign, stringResource(Res.string.inbox_title), badge = unread.takeIf { it > 0 }) {
                    onClose()
                    Cloud.inboxOpen.value = true
                }
                MenuRow(Icons.AutoMirrored.Filled.HelpOutline, stringResource(Res.string.menu_howto)) { showHowTo = true }
            }

            MenuGroup(stringResource(Res.string.menu_section_app)) {
                MenuRow(
                    Icons.Default.Palette,
                    stringResource(Res.string.menu_theme),
                    value = stringResource(themeName(com.example.counter.ui.theme.ThemeState.theme.value))
                ) { showTheme = true }
                MenuToggleRow(Icons.Default.Vibration, stringResource(Res.string.menu_vibration), AppSettings.tapVibration.value) {
                    AppSettings.setTapVibration(it)
                }
                MenuToggleRow(Icons.Default.NotificationsActive, stringResource(Res.string.menu_summary), AppSettings.summaryNotification.value) {
                    AppSettings.setSummaryNotification(it)
                    com.example.counter.tasks.Summary.update()
                }
            }

            MenuGroup(stringResource(Res.string.menu_section_support)) {
                MenuRow(Icons.Default.ChatBubbleOutline, stringResource(Res.string.menu_feedback)) { showFeedback = true }
                MenuRow(Icons.Default.Star, stringResource(Res.string.menu_rate)) { openStoreReviewPage() }
                MenuRow(Icons.Default.PrivacyTip, stringResource(Res.string.menu_privacy)) {
                    openUrl(PRIVACY_URL)
                }
            }

            MenuGroup(stringResource(Res.string.menu_section_account)) {
                if (Cloud.isGuest.value) {
                    MenuRow(Icons.Default.PersonAdd, stringResource(Res.string.account_add)) {
                        onClose()
                        Cloud.showLogin.value = true
                    }
                } else {
                    MenuRow(Icons.AutoMirrored.Filled.Logout, stringResource(Res.string.account_sign_out)) { confirmSignOut = true }
                }
            }

            // Nadiren kullanılan, geri alınamaz işlem: en altta, sade bir bağlantı
            Spacer(Modifier.height(20.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
            ) {
                Text(
                    stringResource(Res.string.menu_version, appVersionName()),
                    fontSize = 12.sp, color = TextSecondary, modifier = Modifier.weight(1f)
                )
                Text(
                    stringResource(Res.string.account_delete),
                    fontSize = 12.sp, color = TextSecondary,
                    modifier = Modifier.clickable { confirmDelete = true }.padding(vertical = 6.dp)
                )
            }
        }
    }

    if (showName) {
        var name by remember { mutableStateOf(userName.orEmpty()) }
        AlertDialog(
            onDismissRequest = { showName = false },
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
                        colors = menuFieldColors()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showName = false
                    val newName = name.trim()
                    userName = newName
                    scope.launch { runCatching { Cloud.renameUser(newName) } }
                }, enabled = name.isNotBlank()) {
                    Text(stringResource(Res.string.save), color = PrimaryNeon, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { showName = false }) { Text(stringResource(Res.string.cancel), color = TextSecondary) } },
            containerColor = CardBackground
        )
    }

    if (showTheme) {
        AlertDialog(
            onDismissRequest = { showTheme = false },
            title = { Text(stringResource(Res.string.menu_theme), color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                // Her tema: zemin renginde küçük kart, içinde vurgu rengi; dokununca hemen uygulanır
                val current = com.example.counter.ui.theme.ThemeState.theme.value
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    com.example.counter.ui.theme.AppTheme.entries.forEach { th ->
                        val selected = th == current
                        Surface(
                            onClick = { AppSettings.setTheme(th) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) SoftFill else CardBackground,
                            border = androidx.compose.foundation.BorderStroke(if (selected) 2.dp else 1.dp, if (selected) PrimaryNeon else LineColor),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = androidx.compose.ui.graphics.Color(th.bg),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color(th.line)),
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Surface(shape = CircleShape, color = androidx.compose.ui.graphics.Color(th.accent), modifier = Modifier.size(16.dp)) {}
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(stringResource(themeName(th)), color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                    Text(stringResource(themeDesc(th)), color = TextSecondary, fontSize = 12.sp)
                                }
                                if (selected) Icon(Icons.Default.CheckCircle, null, tint = PrimaryNeon, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showTheme = false }) {
                    Text(stringResource(Res.string.task_ok), color = PrimaryNeon, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = CardBackground
        )
    }

    if (showHowTo) HowToSheet(onDismiss = { showHowTo = false })

    if (showFeedback) {
        FeedbackDialog(
            onDismiss = { showFeedback = false },
            onSend = { type, text, email ->
                showFeedback = false
                scope.launch {
                    runCatching { Cloud.sendFeedback(type, text, userName, appVersionName(), email) }
                        .onSuccess { showToast(getString(Res.string.feedback_sent)) }
                        .onFailure { showToast(getString(Res.string.network_error)) }
                }
            }
        )
    }

    if (confirmSignOut) {
        SignOutDialog(onDismiss = { confirmSignOut = false }) {
            confirmSignOut = false
            scope.launch {
                Cloud.signOut()
                userName = Cloud.userName()
                onClose()
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(Res.string.account_delete), color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = { Text(stringResource(Res.string.account_delete_confirm), color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    scope.launch {
                        runCatching { Cloud.deleteAccount() }
                            .onSuccess {
                                userName = null
                                Cloud.onAccountDeleted()
                                showToast(getString(Res.string.account_deleted))
                                onClose()
                            }
                            .onFailure { showToast(getString(Res.string.network_error)) }
                    }
                }) { Text(stringResource(Res.string.task_menu_delete), color = PrimaryNeon, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(stringResource(Res.string.cancel), color = TextSecondary) } },
            containerColor = CardBackground
        )
    }
}

@Composable
private fun SignOutDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.account_sign_out), color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = { Text(stringResource(Res.string.account_sign_out_confirm), color = TextSecondary) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(stringResource(Res.string.account_sign_out), color = PrimaryNeon, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.cancel), color = TextSecondary) } },
        containerColor = CardBackground
    )
}

private fun themeName(th: com.example.counter.ui.theme.AppTheme): StringResource = when (th) {
    com.example.counter.ui.theme.AppTheme.KLASIK -> Res.string.theme_classic
    com.example.counter.ui.theme.AppTheme.GECE -> Res.string.theme_night
}

private fun themeDesc(th: com.example.counter.ui.theme.AppTheme): StringResource = when (th) {
    com.example.counter.ui.theme.AppTheme.KLASIK -> Res.string.theme_classic_desc
    com.example.counter.ui.theme.AppTheme.GECE -> Res.string.theme_night_desc
}

@Composable
private fun menuFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedBorderColor = PrimaryNeon,
    unfocusedBorderColor = LineColor,
    cursorColor = PrimaryNeon,
    focusedPlaceholderColor = TextSecondary,
    unfocusedPlaceholderColor = TextSecondary
)

/** Başlıklı, yuvarlak köşeli grup kartı; satırlar arasında ince çizgi. */
@Composable
private fun MenuGroup(title: String?, content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    Spacer(Modifier.height(if (title == null) 12.dp else 18.dp))
    if (title != null) Text(
        text = title,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.6.sp,
        color = TextSecondary,
        modifier = Modifier.padding(start = 6.dp, bottom = 6.dp)
    )
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CardBackground,
        border = androidx.compose.foundation.BorderStroke(1.dp, LineColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(content = content)
    }
}

@Composable
private fun MenuRowIcon(icon: ImageVector) {
    Surface(shape = RoundedCornerShape(10.dp), color = SoftFill, modifier = Modifier.size(32.dp)) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = PrimaryNeon, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun MenuRow(icon: ImageVector, title: String, value: String? = null, badge: Int? = null, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        MenuRowIcon(icon)
        Spacer(Modifier.width(12.dp))
        Text(title, fontSize = 15.sp, color = TextPrimary, modifier = Modifier.weight(1f))
        if (badge != null) {
            Surface(shape = CircleShape, color = PrimaryNeon) {
                Text(
                    if (badge > 9) "9+" else badge.toString(),
                    color = OnAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
            Spacer(Modifier.width(6.dp))
        }
        if (value != null) Text(value, fontSize = 13.sp, color = TextSecondary, maxLines = 1)
        Icon(Icons.Default.ChevronRight, null, tint = TextSecondary.copy(alpha = 0.6f), modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun MenuToggleRow(icon: ImageVector, title: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onChange(!checked) }
            .padding(start = 12.dp, end = 10.dp, top = 4.dp, bottom = 4.dp)
    ) {
        MenuRowIcon(icon)
        Spacer(Modifier.width(12.dp))
        Text(title, fontSize = 15.sp, color = TextPrimary, modifier = Modifier.weight(1f))
        androidx.compose.material3.Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = androidx.compose.material3.SwitchDefaults.colors(
                checkedThumbColor = OnAccent,
                checkedTrackColor = PrimaryNeon,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = SoftFill,
                uncheckedBorderColor = LineColor
            ),
            modifier = Modifier.scale(0.85f)
        )
    }
}

@Composable
private fun MenuSection(title: String) {
    Text(
        text = title,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = TextSecondary,
        modifier = Modifier.padding(start = 16.dp, end = 12.dp, top = 14.dp, bottom = 2.dp)
    )
}

@Composable
private fun MenuItem(icon: ImageVector, title: String, subtitle: String?, badge: Int? = null, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Icon(icon, contentDescription = null, tint = PrimaryNeon, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 15.sp, color = TextPrimary)
            if (subtitle != null) Text(
                subtitle, fontSize = 12.sp, color = TextSecondary, lineHeight = 15.sp,
                // satırlar dengeli bölünsün, tek kelime alt satırda yalnız kalmasın
                style = androidx.compose.ui.text.TextStyle(lineBreak = androidx.compose.ui.text.style.LineBreak.Paragraph)
            )
        }
        if (badge != null) {
            Surface(shape = CircleShape, color = PrimaryNeon) {
                Text(
                    if (badge > 9) "9+" else badge.toString(),
                    color = OnAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun MenuSwitch(icon: ImageVector, title: String, subtitle: String?, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onChange(!checked) }
            .padding(start = 16.dp, end = 12.dp, top = 6.dp, bottom = 6.dp)
    ) {
        Icon(icon, contentDescription = null, tint = PrimaryNeon, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 15.sp, color = TextPrimary)
            if (subtitle != null) Text(
                subtitle, fontSize = 12.sp, color = TextSecondary, lineHeight = 15.sp,
                style = androidx.compose.ui.text.TextStyle(lineBreak = androidx.compose.ui.text.style.LineBreak.Paragraph)
            )
        }
        androidx.compose.material3.Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = androidx.compose.material3.SwitchDefaults.colors(
                checkedThumbColor = OnAccent,
                checkedTrackColor = PrimaryNeon,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = CardBackground,
                uncheckedBorderColor = LineColor
            )
        )
    }
}

/** Nasıl kullanılır: kısa bölümler. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HowToSheet(onDismiss: () -> Unit) {
    val sections = listOf(
        Triple(Icons.Default.TouchApp, Res.string.howto_1_t, Res.string.howto_1_b),
        Triple(Icons.Default.Flag, Res.string.howto_2_t, Res.string.howto_2_b),
        Triple(Icons.Default.TaskAlt, Res.string.howto_3_t, Res.string.howto_3_b),
        Triple(Icons.Default.AutoStories, Res.string.howto_6_t, Res.string.howto_6_b),
        Triple(Icons.Default.Groups, Res.string.howto_4_t, Res.string.howto_4_b),
        Triple(Icons.Default.Translate, Res.string.howto_5_t, Res.string.howto_5_b)
    )
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = DarkBackground
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, bottom = 32.dp)
        ) {
            // Başlık + kapat (kaydırmalı sayfada çıkış hep görünür olsun)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(Res.string.menu_howto), fontSize = 22.sp, color = TextPrimary, modifier = Modifier.weight(1f))
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = stringResource(Res.string.cd_close), tint = TextSecondary)
                }
            }
            sections.forEach { (icon, t, b) ->
                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.Top) {
                    // Her bölüm için yuvarlak ikon: hangi ekranla ilgili olduğu bir bakışta anlaşılsın
                    Surface(shape = CircleShape, color = SoftFill, modifier = Modifier.size(40.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(icon, contentDescription = null, tint = PrimaryNeon, modifier = Modifier.size(22.dp))
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(t), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Spacer(Modifier.height(2.dp))
                        Text(stringResource(b), fontSize = 14.sp, lineHeight = 20.sp, color = TextSecondary)
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
            androidx.compose.material3.Button(
                onClick = onDismiss,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = PrimaryNeon, contentColor = OnAccent),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) { Text(stringResource(Res.string.ok), fontSize = 16.sp) }
        }
    }
}

/** Geri bildirim: tür seç (eksik / öneri / talep) ve yaz. */
@Composable
private fun FeedbackDialog(onDismiss: () -> Unit, onSend: (type: String, text: String, email: String?) -> Unit) {
    val types = listOf("bug" to Res.string.feedback_type_bug, "idea" to Res.string.feedback_type_idea, "request" to Res.string.feedback_type_request)
    var type by remember { mutableStateOf("bug") }
    var text by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    val accountEmail = Cloud.userEmail()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.menu_feedback), color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    types.forEach { (key, label) ->
                        FilterChip(
                            selected = type == key,
                            onClick = { type = key },
                            label = { Text(stringResource(label), fontSize = 13.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Color.Transparent,
                                labelColor = TextSecondary,
                                selectedContainerColor = PrimaryNeon,
                                selectedLabelColor = OnAccent
                            )
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it.take(2000) },
                    placeholder = { Text(stringResource(Res.string.feedback_hint)) },
                    minLines = 4,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    colors = menuFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                if (accountEmail != null) {
                    // Hesapla giriş yapılmış: e-posta kendiliğinden gider, ayrıca sorulmaz
                    Text(stringResource(Res.string.feedback_account_email, accountEmail), fontSize = 12.sp, color = TextSecondary, lineHeight = 16.sp)
                } else {
                    // Misafir: isteğe bağlı e-posta
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it.take(100) },
                        label = { Text(stringResource(Res.string.feedback_email_optional)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Email),
                        colors = menuFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(stringResource(Res.string.feedback_email_why), fontSize = 12.sp, color = TextSecondary, lineHeight = 16.sp)
                }
                // E-postayla da ulaşılabilsin
                Spacer(Modifier.height(10.dp))
                Text(
                    text = stringResource(Res.string.feedback_email, CONTACT_EMAIL),
                    fontSize = 13.sp,
                    color = PrimaryNeon,
                    modifier = Modifier.clickable { openUrl("mailto:$CONTACT_EMAIL?subject=Zikirmatik") }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSend(type, text, email.takeIf { it.isNotBlank() }) }, enabled = text.isNotBlank()) {
                Text(stringResource(Res.string.feedback_send), color = PrimaryNeon, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.cancel), color = TextSecondary) } },
        containerColor = CardBackground
    )
}

/** Uygulamanın iletişim adresi (gizlilik politikasında da yazar). */
const val CONTACT_EMAIL = "appviaco@gmail.com"
