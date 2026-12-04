package com.example.counter.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.counter.Invite
import com.example.counter.R
import com.example.counter.model.PresetDhikrRepository
import com.example.counter.tasks.TaskPeriod
import com.example.counter.tasks.TaskRepository
import com.example.counter.ui.theme.CardBackground
import com.example.counter.ui.theme.LineColor
import com.example.counter.ui.theme.OnAccent
import com.example.counter.ui.theme.PrimaryNeon
import com.example.counter.ui.theme.SoftFill
import com.example.counter.ui.theme.TextPrimary
import com.example.counter.ui.theme.TextSecondary
import java.text.NumberFormat

/**
 * Linkle gelen zikir daveti. Sayaç sıfırdan başlar; kişi "sadece bugün" ya da
 * düzenli (günlük/haftalık/aylık) seçip başlar. Görev olarak eklenir.
 */
@Composable
fun InviteDialog(invite: Invite, onDismiss: () -> Unit, onStarted: (String) -> Unit) {
    val context = LocalContext.current
    val nf = remember { NumberFormat.getInstance() }
    val preset = invite.presetId?.let { id -> PresetDhikrRepository.presets.find { it.id == id } }
    val title = preset?.let { stringResource(it.titleRes) } ?: invite.name.orEmpty()
    val regular = invite.period ?: TaskPeriod.DAILY
    // false = sadece bugün, true = düzenli
    var repeat by remember { mutableStateOf(invite.period != null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = CardBackground, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(shape = CircleShape, color = SoftFill, modifier = Modifier.size(56.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Favorite, null, tint = PrimaryNeon, modifier = Modifier.size(26.dp))
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text(stringResource(R.string.invite_title), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary, textAlign = TextAlign.Center)
                Spacer(Modifier.height(6.dp))
                Text(stringResource(R.string.invite_text), fontSize = 14.sp, color = TextSecondary, textAlign = TextAlign.Center)
                Spacer(Modifier.height(18.dp))

                // Zikir ve hedef
                Surface(
                    shape = RoundedCornerShape(16.dp), color = SoftFill,
                    border = BorderStroke(1.dp, LineColor), modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(title, fontSize = 19.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(4.dp))
                        Text(stringResource(R.string.invite_target, nf.format(invite.target)), fontSize = 15.sp, color = TextSecondary)
                    }
                }
                Spacer(Modifier.height(14.dp))

                // Ne sıklıkla?
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    InviteChip(stringResource(R.string.invite_today), !repeat, Modifier.weight(1f)) { repeat = false }
                    InviteChip(
                        stringResource(when (regular) {
                            TaskPeriod.DAILY -> R.string.period_daily
                            TaskPeriod.WEEKLY -> R.string.period_weekly
                            TaskPeriod.MONTHLY -> R.string.period_monthly
                        }),
                        repeat, Modifier.weight(1f)
                    ) { repeat = true }
                }
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.invite_note), fontSize = 12.sp, color = TextSecondary, textAlign = TextAlign.Center)
                Spacer(Modifier.height(18.dp))

                Button(
                    onClick = {
                        val period = if (repeat) regular else TaskPeriod.DAILY
                        val duration = if (repeat) null else 1
                        // Aynı zikir zaten açık bir görevse onu kullan, yenisini ekleme
                        val existing = TaskRepository.all(context).firstOrNull {
                            it.isActive() && it.groupId == null && !it.hatim && it.period == period &&
                                it.target == invite.target &&
                                (if (invite.presetId != null) it.presetId == invite.presetId else it.customName == invite.name)
                        }
                        val task = existing ?: TaskRepository.create(
                            context, invite.presetId, if (invite.presetId == null) invite.name else null,
                            invite.target, period, duration, null
                        )
                        onStarted(task.id)
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon, contentColor = OnAccent),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) { Text(stringResource(R.string.invite_start), fontSize = 16.sp, fontWeight = FontWeight.SemiBold) }
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.invite_later), color = TextSecondary)
                }
            }
        }
    }
}

@Composable
private fun InviteChip(text: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) PrimaryNeon else CardBackground,
        border = BorderStroke(1.dp, if (selected) PrimaryNeon else LineColor),
        modifier = modifier
    ) {
        Text(
            text, fontSize = 14.sp, textAlign = TextAlign.Center,
            color = if (selected) OnAccent else TextPrimary,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            modifier = Modifier.padding(vertical = 10.dp)
        )
    }
}
