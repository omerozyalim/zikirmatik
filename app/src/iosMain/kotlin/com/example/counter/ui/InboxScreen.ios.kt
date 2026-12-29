package com.example.counter.ui


import com.example.counter.res.Res
import com.example.counter.res.*

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import com.example.counter.platform.loadRemoteImage
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.counter.platform.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.clickable
import com.example.counter.platform.openStoreReviewPage
import com.example.counter.platform.openUrl
import com.example.counter.inbox.Announcement
import com.example.counter.inbox.AnnouncementRepository
import com.example.counter.ui.theme.CardBackground
import com.example.counter.ui.theme.DarkBackground
import com.example.counter.ui.theme.LineColor
import com.example.counter.ui.theme.OnAccent
import com.example.counter.ui.theme.PrimaryNeon
import com.example.counter.ui.theme.SoftFill
import com.example.counter.ui.theme.TextPrimary
import com.example.counter.ui.theme.TextSecondary
import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSDateFormatterLongStyle
import platform.Foundation.NSDateFormatterNoStyle
import platform.Foundation.dateWithTimeIntervalSince1970

/** Duyurular (mesaj kutusu): geliştiriciden gelen mesajlar, en yenisi üstte. */
@Composable
fun InboxScreen(onClose: () -> Unit) {
    val list by AnnouncementRepository.items
    val loading by AnnouncementRepository.loading
    // Açıldığı andaki okunmamışlar: bu ekranda "Yeni" olarak vurgulanır
    val unreadAtOpen = remember { list.filter { !AnnouncementRepository.isRead(it.id) }.map { it.id }.toMutableSet() }

    LaunchedEffect(Unit) {
        val before = AnnouncementRepository.items.value.map { it.id }.toSet()
        AnnouncementRepository.refresh()
        AnnouncementRepository.items.value.forEach { if (it.id !in before && !AnnouncementRepository.isRead(it.id)) unreadAtOpen += it.id }
        AnnouncementRepository.markAllRead()
    }

    var confirmClear by remember { mutableStateOf(false) }
    if (confirmClear) androidx.compose.material3.AlertDialog(
        onDismissRequest = { confirmClear = false },
        title = { Text(stringResource(Res.string.inbox_clear_title)) },
        text = { Text(stringResource(Res.string.inbox_clear_msg)) },
        confirmButton = {
            androidx.compose.material3.TextButton(onClick = { confirmClear = false; AnnouncementRepository.clearAll() }) {
                Text(stringResource(Res.string.inbox_clear_yes), color = PrimaryNeon)
            }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = { confirmClear = false }) { Text(stringResource(Res.string.cancel), color = TextSecondary) }
        }
    )
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(color = DarkBackground, modifier = Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize().safeDrawingPadding()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 8.dp)
                ) {
                    IconButton(onClick = onClose) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.cd_close), tint = TextPrimary)
                    }
                    Text(
                        stringResource(Res.string.inbox_title),
                        fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    if (list.isNotEmpty()) IconButton(onClick = { confirmClear = true }) {
                        Icon(Icons.Outlined.DeleteSweep, contentDescription = stringResource(Res.string.inbox_clear_yes), tint = TextPrimary)
                    }
                    if (loading) CircularProgressIndicator(color = PrimaryNeon, strokeWidth = 2.dp, modifier = Modifier.padding(end = 16.dp).size(18.dp))
                }

                if (list.isEmpty()) {
                    if (!loading) EmptyInbox()
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 80.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(list, key = { it.id }) { a -> AnnouncementCard(a, isNew = a.id in unreadAtOpen) }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnnouncementCard(a: Announcement, isNew: Boolean) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isNew) SoftFill else CardBackground,
        border = BorderStroke(1.dp, if (isNew) PrimaryNeon.copy(alpha = 0.6f) else LineColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
        if (a.imageUrl.isNotBlank()) AnnouncementImage(a.imageUrl)
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (a.timeMillis > 0) Text(
                    longDate(a.timeMillis),
                    fontSize = 12.sp, color = TextSecondary, modifier = Modifier.weight(1f)
                ) else Spacer(Modifier.weight(1f))
                if (isNew) Surface(shape = RoundedCornerShape(50), color = PrimaryNeon) {
                    Text(
                        stringResource(Res.string.inbox_new), color = OnAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
            if (a.title.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(a.title, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary, lineHeight = 22.sp)
            }
            if (a.body.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                // Uzun basınca kopyalanabilsin (link, kod vb.)
                SelectionContainer {
                    Text(a.body, fontSize = 15.sp, color = TextPrimary.copy(alpha = 0.85f), lineHeight = 21.sp)
                }
            }
            if (a.link.isNotBlank()) {
                Spacer(Modifier.height(14.dp))
                // 5 yıldız sadece mağaza linkli duyurularda
                if (isStoreLink(a.link)) {
                    Text(
                        "★★★★★",
                        fontSize = 30.sp, letterSpacing = 4.sp,
                        color = androidx.compose.ui.graphics.Color(0xFFC9A24A),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = PrimaryNeon,
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth().clickable {
                        if (a.link.equals("yorum", ignoreCase = true)) openStoreReviewPage() else openUrl(a.link)
                    }
                ) {
                    Text(
                        a.linkLabel.ifBlank { stringResource(Res.string.menu_rate) },
                        color = OnAccent, fontSize = 15.sp, fontWeight = FontWeight.Bold,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                    )
                }
            }
        }
        }
    }
}

@Composable
private fun EmptyInbox() {
    Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(shape = CircleShape, color = SoftFill, modifier = Modifier.size(72.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.Campaign, null, tint = PrimaryNeon, modifier = Modifier.size(34.dp))
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(stringResource(Res.string.inbox_empty), fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            Spacer(Modifier.height(6.dp))
            Text(stringResource(Res.string.inbox_empty_desc), fontSize = 14.sp, color = TextSecondary, textAlign = TextAlign.Center)
        }
    }
}


private fun longDate(ms: Long): String {
    val f = NSDateFormatter()
    f.dateStyle = NSDateFormatterLongStyle
    f.timeStyle = NSDateFormatterNoStyle
    return f.stringFromDate(NSDate.dateWithTimeIntervalSince1970(ms / 1000.0))
}


@Composable
private fun AnnouncementImage(url: String) {
    var bmp by remember(url) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(url) { bmp = loadRemoteImage(url) }
    if (bmp == null) {
        Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f).background(SoftFill))
    }
    bmp?.let {
        Image(
            bitmap = it, contentDescription = null, contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f)
        )
    }
}


/** Mağaza/indirme bağlantısı mı? Öyleyse duyuruda 5 yıldız gösterilir (grup linkinde gösterilmez). */
private fun isStoreLink(link: String): Boolean =
    link.equals("yorum", ignoreCase = true) ||
        link.contains("play.google.com") ||
        link.contains("apps.apple.com") ||
        link.contains("zikirmatik-f05b2.web.app/indir")
