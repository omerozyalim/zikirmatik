package com.example.counter.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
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
import androidx.compose.material.icons.filled.Translate
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.foundation.layout.Box
import com.example.counter.ui.theme.SoftFill
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.counter.R
import com.example.counter.group.FeedbackRepository
import com.example.counter.group.GroupRepository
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
        Icon(Icons.Default.Menu, contentDescription = stringResource(R.string.menu_title), tint = TextPrimary)
    }
}

private fun appVersion(context: Context): String =
    runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: ""

/** ☰ menünün içeriği: profil, görünüm, dil, nasıl kullanılır, geri bildirim, gizlilik, hesap. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppMenuDrawer(onClose: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var userName by remember { mutableStateOf(GroupRepository.userName(context)) }

    var showName by remember { mutableStateOf(false) }
    var showTheme by remember { mutableStateOf(false) }
    var showHowTo by remember { mutableStateOf(false) }
    var showFeedback by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }

    ModalDrawerSheet(
        drawerContainerColor = DarkBackground,
        // Ekranın yaklaşık %80'i, solda
        modifier = Modifier.fillMaxWidth(0.8f)
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(vertical = 16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp)
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    fontSize = 20.sp,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, contentDescription = stringResource(R.string.cd_close), tint = TextSecondary)
                }
            }
            HorizontalDivider(color = LineColor, modifier = Modifier.padding(vertical = 8.dp))

            MenuSection(stringResource(R.string.menu_section_profile))
            MenuItem(
                Icons.Default.Person,
                stringResource(R.string.menu_profile),
                userName?.takeIf { it.isNotBlank() } ?: stringResource(R.string.menu_profile_empty)
            ) { showName = true }

            MenuSection(stringResource(R.string.menu_section_app))
            MenuItem(
                Icons.Default.Palette,
                stringResource(R.string.menu_theme),
                stringResource(themeName(com.example.counter.ui.theme.ThemeState.theme.value))
            ) { showTheme = true }
            MenuItem(Icons.AutoMirrored.Filled.HelpOutline, stringResource(R.string.menu_howto), null) { showHowTo = true }

            MenuSection(stringResource(R.string.menu_section_support))
            MenuItem(Icons.Default.ChatBubbleOutline, stringResource(R.string.menu_feedback), stringResource(R.string.menu_feedback_desc)) {
                showFeedback = true
            }
            MenuItem(Icons.Default.PrivacyTip, stringResource(R.string.menu_privacy), null) {
                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_URL))) }
            }

            MenuSection(stringResource(R.string.menu_section_account))
            MenuItem(Icons.Default.DeleteOutline, stringResource(R.string.account_delete), null) { confirmDelete = true }

            Spacer(Modifier.height(24.dp))
            Text(
                text = stringResource(R.string.menu_version, appVersion(context)),
                fontSize = 12.sp,
                color = TextSecondary,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }

    if (showName) {
        var name by remember { mutableStateOf(userName.orEmpty()) }
        AlertDialog(
            onDismissRequest = { showName = false },
            title = { Text(stringResource(R.string.name_title), color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text(stringResource(R.string.name_desc), color = TextSecondary, fontSize = 14.sp)
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it.take(30) },
                        placeholder = { Text(stringResource(R.string.name_hint)) },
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
                    scope.launch { runCatching { GroupRepository.renameUser(context, newName) } }
                }, enabled = name.isNotBlank()) {
                    Text(stringResource(R.string.save), color = PrimaryNeon, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { showName = false }) { Text(stringResource(R.string.cancel), color = TextSecondary) } },
            containerColor = CardBackground
        )
    }

    if (showTheme) {
        AlertDialog(
            onDismissRequest = { showTheme = false },
            title = { Text(stringResource(R.string.menu_theme), color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                // Her tema: zemin renginde küçük kart, içinde vurgu rengi; dokununca hemen uygulanır
                val current = com.example.counter.ui.theme.ThemeState.theme.value
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    com.example.counter.ui.theme.AppTheme.entries.forEach { th ->
                        val selected = th == current
                        Surface(
                            onClick = { AppSettings.setTheme(context, th) },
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
                    Text(stringResource(R.string.task_ok), color = PrimaryNeon, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = CardBackground
        )
    }

    if (showHowTo) HowToSheet(onDismiss = { showHowTo = false })

    if (showFeedback) {
        FeedbackDialog(
            onDismiss = { showFeedback = false },
            onSend = { type, text ->
                showFeedback = false
                scope.launch {
                    runCatching { FeedbackRepository.send(type, text, userName, appVersion(context)) }
                        .onSuccess { Toast.makeText(context, R.string.feedback_sent, Toast.LENGTH_LONG).show() }
                        .onFailure { Toast.makeText(context, R.string.network_error, Toast.LENGTH_LONG).show() }
                }
            }
        )
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.account_delete), color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = { Text(stringResource(R.string.account_delete_confirm), color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    scope.launch {
                        runCatching { GroupRepository.deleteAccount(context) }
                            .onSuccess {
                                userName = null
                                Toast.makeText(context, R.string.account_deleted, Toast.LENGTH_LONG).show()
                                onClose()
                            }
                            .onFailure { Toast.makeText(context, R.string.network_error, Toast.LENGTH_LONG).show() }
                    }
                }) { Text(stringResource(R.string.task_menu_delete), color = PrimaryNeon, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(stringResource(R.string.cancel), color = TextSecondary) } },
            containerColor = CardBackground
        )
    }
}

private fun themeName(th: com.example.counter.ui.theme.AppTheme): Int = when (th) {
    com.example.counter.ui.theme.AppTheme.KLASIK -> R.string.theme_classic
    com.example.counter.ui.theme.AppTheme.ZUMRUT -> R.string.theme_emerald
    com.example.counter.ui.theme.AppTheme.LACIVERT -> R.string.theme_navy
    com.example.counter.ui.theme.AppTheme.BORDO -> R.string.theme_burgundy
    com.example.counter.ui.theme.AppTheme.GECE -> R.string.theme_night
}

private fun themeDesc(th: com.example.counter.ui.theme.AppTheme): Int = when (th) {
    com.example.counter.ui.theme.AppTheme.KLASIK -> R.string.theme_classic_desc
    com.example.counter.ui.theme.AppTheme.ZUMRUT -> R.string.theme_emerald_desc
    com.example.counter.ui.theme.AppTheme.LACIVERT -> R.string.theme_navy_desc
    com.example.counter.ui.theme.AppTheme.BORDO -> R.string.theme_burgundy_desc
    com.example.counter.ui.theme.AppTheme.GECE -> R.string.theme_night_desc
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
private fun MenuItem(icon: ImageVector, title: String, subtitle: String?, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Icon(icon, contentDescription = null, tint = PrimaryNeon, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, fontSize = 15.sp, color = TextPrimary)
            if (subtitle != null) Text(
                subtitle, fontSize = 12.sp, color = TextSecondary, lineHeight = 15.sp,
                // satırlar dengeli bölünsün, tek kelime alt satırda yalnız kalmasın
                style = androidx.compose.ui.text.TextStyle(lineBreak = androidx.compose.ui.text.style.LineBreak.Paragraph)
            )
        }
    }
}

/** Nasıl kullanılır: kısa bölümler. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HowToSheet(onDismiss: () -> Unit) {
    val sections = listOf(
        Triple(Icons.Default.TouchApp, R.string.howto_1_t, R.string.howto_1_b),
        Triple(Icons.Default.Flag, R.string.howto_2_t, R.string.howto_2_b),
        Triple(Icons.Default.TaskAlt, R.string.howto_3_t, R.string.howto_3_b),
        Triple(Icons.Default.AutoStories, R.string.howto_6_t, R.string.howto_6_b),
        Triple(Icons.Default.Groups, R.string.howto_4_t, R.string.howto_4_b),
        Triple(Icons.Default.Translate, R.string.howto_5_t, R.string.howto_5_b)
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
            Text(stringResource(R.string.menu_howto), fontSize = 22.sp, color = TextPrimary)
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
        }
    }
}

/** Geri bildirim: tür seç (eksik / öneri / talep) ve yaz. */
@Composable
private fun FeedbackDialog(onDismiss: () -> Unit, onSend: (type: String, text: String) -> Unit) {
    val types = listOf("bug" to R.string.feedback_type_bug, "idea" to R.string.feedback_type_idea, "request" to R.string.feedback_type_request)
    var type by remember { mutableStateOf("bug") }
    var text by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.menu_feedback), color = TextPrimary, fontWeight = FontWeight.Bold) },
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
                    placeholder = { Text(stringResource(R.string.feedback_hint)) },
                    minLines = 4,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    colors = menuFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                // E-postayla da ulaşılabilsin
                val ctx = androidx.compose.ui.platform.LocalContext.current
                Spacer(Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.feedback_email, CONTACT_EMAIL),
                    fontSize = 13.sp,
                    color = PrimaryNeon,
                    modifier = Modifier.clickable {
                        runCatching {
                            ctx.startActivity(
                                android.content.Intent(android.content.Intent.ACTION_SENDTO, android.net.Uri.parse("mailto:$CONTACT_EMAIL"))
                                    .putExtra(android.content.Intent.EXTRA_SUBJECT, "Zikirmatik")
                            )
                        }
                    }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSend(type, text) }, enabled = text.isNotBlank()) {
                Text(stringResource(R.string.feedback_send), color = PrimaryNeon, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel), color = TextSecondary) } },
        containerColor = CardBackground
    )
}

/** Uygulamanın iletişim adresi (gizlilik politikasında da yazar). */
const val CONTACT_EMAIL = "appviaco@gmail.com"
